package com.dsa.chat.config;

import com.dsa.chat.domain.*;
import com.dsa.chat.service.AIChatService;
import com.dsa.chat.service.ChatMessageService;
import com.dsa.chat.service.DirectMessageService;
import com.dsa.chat.service.DsaUserService;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ChatWebSocketHandler.class);

    private static final String USERNAME_ATTRIBUTE = "username";
    private static final String USER_ID_ATTRIBUTE = "userId";

    private final ChatMessageService chatMessageService;
    private final DsaUserService userService;
    private final AIChatService aiChatService;
    private final DirectMessageService directMessageService;
    private final ObjectMapper objectMapper;
    private final ExecutorService executorService;

    private final Set<WebSocketSession> sessions =
            ConcurrentHashMap.newKeySet();

    private final Map<Long, Set<WebSocketSession>> userSessions =
            new ConcurrentHashMap<>();

    public ChatWebSocketHandler(
            ChatMessageService chatMessageService,
            DsaUserService userService,
            AIChatService aiChatService,
            DirectMessageService directMessageService,
            ObjectMapper objectMapper,
            @Qualifier("chatExecutor") ExecutorService executorService) {

        this.chatMessageService = chatMessageService;
        this.userService = userService;
        this.aiChatService = aiChatService;
        this.directMessageService = directMessageService;
        this.objectMapper = objectMapper;
        this.executorService = executorService;
    }

    private String getUsername(WebSocketSession session) {

        return (String) session.getAttributes().get(USERNAME_ATTRIBUTE);
    }

    private Long getUserId(WebSocketSession session) {

        Object userId = session.getAttributes().get(USER_ID_ATTRIBUTE);

        if (userId instanceof Number number) {
            return number.longValue();
        }

        return null;
    }

    @Override
    public void afterConnectionEstablished(
            WebSocketSession session) throws Exception {

        String username = getUsername(session);

        if (username == null || username.isBlank()) {

            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        UserSearchResponse user =
                userService.retrieveUserByUsername(username);

        if (user == null || user.getUser() == null) {

            LOGGER.warn("User not found: {}", username);

            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        long userId = user.getUser().getUserId();

        if (userId <= 0) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        session.getAttributes().put(USER_ID_ATTRIBUTE, userId);

        sessions.add(session);

        userSessions.compute(userId, (id, activeSessions) -> {

            if (activeSessions == null) {
                activeSessions = ConcurrentHashMap.newKeySet();
            }

            activeSessions.add(session);

            return activeSessions;
        });

        LOGGER.info(
                "User connected: {} with user ID: {}",
                username,
                userId
        );
    }

    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage message) throws Exception {

        String username = getUsername(session);
        Long userId = getUserId(session);

        if (username == null || username.isBlank()
                || userId == null || userId <= 0
                || !sessions.contains(session)) {

            LOGGER.warn("Unauthenticated WebSocket session");

            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }

        String payload = message.getPayload().trim();

        if (payload.isEmpty()) {

            LOGGER.info("Message is empty");
            return;
        }

        try {

            // JSON-based WebSocket message
            if (payload.startsWith("{")) {

                WebSocketMessage webSocketMessage;

                try {

                    webSocketMessage = objectMapper.readValue(
                            payload,
                            WebSocketMessage.class
                    );

                } catch (Exception exception) {

                    sendError(session, "Invalid WebSocket message format");
                    return;
                }

                handleWebSocketMessage(
                        session,
                        userId,
                        username,
                        webSocketMessage
                );

            } else {

                // Existing plain-text chat compatibility
                handleChatMessage(
                        session,
                        userId,
                        username,
                        payload
                );
            }

        } catch (IllegalArgumentException exception) {

            sendError(session, exception.getMessage());

        } catch (Exception exception) {

            LOGGER.error(
                    "Failed to process WebSocket message for user {}",
                    userId,
                    exception
            );

            sendError(session, "Unable to process message");
        }
    }

    private void handleWebSocketMessage(
            WebSocketSession session,
            long userId,
            String username,
            WebSocketMessage message) throws Exception {

        if (message == null || message.getType() == null) {

            sendError(session, "Message type is required");
            return;
        }

        switch (message.getType()) {

            case CHAT -> handleChatMessage(
                    session,
                    userId,
                    username,
                    message.getContent()
            );

            case DIRECT_MESSAGE -> handleDirectMessage(
                    userId,
                    username,
                    message
            );

            case MESSAGE_READ -> handleMessageRead(
                    session,
                    userId,
                    message
            );

            case AI -> handleAiRequest(
                    session,
                    username,
                    message.getContent()
            );

            default -> sendError(
                    session,
                    "Unsupported message type"
            );
        }
    }

    private void handleChatMessage(
            WebSocketSession session,
            long userId,
            String username,
            String payload) {

        validateContent(payload);

        payload = payload.trim();

        // Save general chat message to database
        ChatMessageAddUpdateRequest request =
                new ChatMessageAddUpdateRequest();

        request.setUserId(userId);
        request.setContent(payload);
        request.setSentDatetime(LocalDateTime.now());

        chatMessageService.sendMessage(request);

        // Preserve existing general chat format
        String chatMessage = "[" + username + "]: " + payload;

        LOGGER.info("Chat message received from user: {}", username);

        broadcastMessage(chatMessage);

        // Preserve existing @AI functionality
        if (isAiCommand(payload)) {

            String question = payload.substring(3).trim();

            if (question.isEmpty()) {

                sendToSession(
                        session,
                        "[DSA AI]: Please enter a question."
                );

                return;
            }

            processAiMessage(session, username, question);
        }
    }

    private void handleDirectMessage(
            long senderId,
            String username,
            WebSocketMessage message) {

        if (message.getReceiverId() == null
                || message.getReceiverId() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid receiver ID"
            );
        }

        if (senderId == message.getReceiverId()) {

            throw new IllegalArgumentException(
                    "Cannot send a message to yourself"
            );
        }

        validateContent(message.getContent());

        DirectMessageAddUpdateRequest request =
                new DirectMessageAddUpdateRequest();

        request.setSenderId(senderId);
        request.setReceiverId(message.getReceiverId());
        request.setContent(message.getContent().trim());

        // Save direct message to PostgreSQL
        DirectMessageAddUpdateResponse response =
                directMessageService.saveMessage(request);

        DirectMessage directMessage = response.getDirectMessage();

        if (directMessage == null) {

            throw new IllegalStateException(
                    "Failed to save direct message"
            );
        }

        DirectMessageWebSocketResponse webSocketResponse =
                new DirectMessageWebSocketResponse();

        webSocketResponse.setType(
                WebSocketMessageType.DIRECT_MESSAGE
        );

        webSocketResponse.setDirectMessageId(
                directMessage.getDirectMessageId()
        );

        webSocketResponse.setSenderId(
                directMessage.getSenderId()
        );

        webSocketResponse.setSenderUsername(username);

        webSocketResponse.setReceiverId(
                directMessage.getReceiverId()
        );

        webSocketResponse.setContent(
                directMessage.getContent()
        );

        webSocketResponse.setSentDatetime(
                directMessage.getSentDatetime()
        );

        webSocketResponse.setReadDatetime(
                directMessage.getReadDatetime()
        );

        String payload =
                objectMapper.writeValueAsString(webSocketResponse);

        // Send confirmation to sender
        sendToUser(senderId, payload);

        // Send message to receiver
        sendToUser(directMessage.getReceiverId(), payload);

        LOGGER.info(
                "Direct message {} saved from user {} to user {}",
                directMessage.getDirectMessageId(),
                senderId,
                directMessage.getReceiverId()
        );
    }

    private void handleMessageRead(
            WebSocketSession session,
            long userId,
            WebSocketMessage message) {

        if (message.getDirectMessageId() == null
                || message.getDirectMessageId() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid direct message ID"
            );
        }

        boolean updated = directMessageService.markMessageAsRead(
                message.getDirectMessageId(),
                userId
        );

        Map<String, Object> response = Map.of(
                "type", WebSocketMessageType.MESSAGE_READ.name(),
                "directMessageId", message.getDirectMessageId(),
                "success", updated
        );

        String payload = objectMapper.writeValueAsString(response);

        sendToSession(session, payload);
    }

    private void handleAiRequest(
            WebSocketSession session,
            String username,
            String question) {

        validateContent(question);

        processAiMessage(
                session,
                username,
                question.trim()
        );
    }

    private boolean isAiCommand(String payload) {

        return payload.regionMatches(
                true, 0, "@AI", 0, 3)
                && (payload.length() == 3
                || Character.isWhitespace(payload.charAt(3)));
    }

    private void processAiMessage(
            WebSocketSession session,
            String username,
            String question) {

        try {

            executorService.submit(() -> {

                try {

                    LOGGER.info(
                            "Processing AI request from user: {}",
                            username
                    );

                    String aiResponse = aiChatService.askAI(question);

                    if (aiResponse == null || aiResponse.isBlank()) {

                        sendToSession(
                                session,
                                "[DSA AI]: No response was generated."
                        );

                        return;
                    }

                    String aiMessage = "[DSA AI]: " + aiResponse;

                    LOGGER.info(
                            "AI response generated for user: {}",
                            username
                    );

                    broadcastMessage(aiMessage);

                } catch (Exception exception) {

                    LOGGER.error(
                            "AI request failed for user: {}",
                            username,
                            exception
                    );

                    sendToSession(
                            session,
                            "[DSA AI]: Sorry, I couldn't process your request."
                    );
                }
            });

        } catch (RejectedExecutionException exception) {

            LOGGER.error(
                    "AI executor rejected request",
                    exception
            );

            sendToSession(
                    session,
                    "[DSA AI]: AI is currently unavailable."
            );
        }
    }

    private void sendToUser(long userId, String message) {

        Set<WebSocketSession> activeSessions =
                userSessions.get(userId);

        if (activeSessions == null || activeSessions.isEmpty()) {

            LOGGER.debug("User {} is offline", userId);
            return;
        }

        for (WebSocketSession session : activeSessions) {

            sendToSession(session, message);
        }
    }

    private void sendToSession(
            WebSocketSession session,
            String message) {

        if (!session.isOpen()) {

            removeSession(session);
            return;
        }

        try {

            synchronized (session) {

                if (session.isOpen()) {

                    session.sendMessage(
                            new TextMessage(message)
                    );
                }
            }

        } catch (IOException | IllegalStateException exception) {

            LOGGER.warn(
                    "Failed to send message to session {}",
                    session.getId(),
                    exception
            );

            removeSession(session);

            try {

                if (session.isOpen()) {
                    session.close(CloseStatus.SERVER_ERROR);
                }

            } catch (IOException ignored) {
                // Connection already closed
            }
        }
    }

    private void broadcastMessage(String message) {

        for (WebSocketSession client : sessions) {

            sendToSession(client, message);
        }
    }

    private void sendError(
            WebSocketSession session,
            String message) {

        try {

            Map<String, Object> response = Map.of(
                    "type", WebSocketMessageType.ERROR.name(),
                    "content", message != null
                            ? message
                            : "An unexpected error occurred"
            );

            sendToSession(
                    session,
                    objectMapper.writeValueAsString(response)
            );

        } catch (Exception exception) {

            LOGGER.error(
                    "Failed to send WebSocket error",
                    exception
            );
        }
    }

    private void validateContent(String content) {

        if (content == null || content.isBlank()) {

            throw new IllegalArgumentException(
                    "Message content cannot be empty"
            );
        }

        if (content.trim().length() > 4000) {

            throw new IllegalArgumentException(
                    "Message content cannot exceed 4000 characters"
            );
        }
    }

    private boolean removeSession(WebSocketSession session) {

        boolean removed = sessions.remove(session);

        Long userId = getUserId(session);

        if (userId != null) {

            userSessions.computeIfPresent(
                    userId,
                    (id, activeSessions) -> {

                        activeSessions.remove(session);

                        return activeSessions.isEmpty()
                                ? null
                                : activeSessions;
                    }
            );
        }

        return removed;
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status) throws Exception {

        String username = getUsername(session);
        Long userId = getUserId(session);

        boolean removed = removeSession(session);

        LOGGER.info("User disconnected: {}", username);

        if (removed
                && username != null
                && userId != null
                && !userSessions.containsKey(userId)) {

            broadcastMessage(username + " is now offline");
        }
    }

    @Override
    public void handleTransportError(
            WebSocketSession session,
            Throwable exception) throws Exception {

        LOGGER.warn(
                "WebSocket error for session {}",
                session.getId(),
                exception
        );

        removeSession(session);

        if (session.isOpen()) {

            session.close(CloseStatus.SERVER_ERROR);
        }
    }

    @PreDestroy
    public void shutdown() {

        LOGGER.info("Shutting down WebSocket handler");

        for (WebSocketSession session : sessions) {

            try {

                if (session.isOpen()) {

                    session.close(CloseStatus.GOING_AWAY);
                }

            } catch (IOException exception) {

                LOGGER.warn(
                        "Failed to close session {}",
                        session.getId(),
                        exception
                );
            }
        }

        sessions.clear();
        userSessions.clear();

        executorService.shutdown();
    }
}