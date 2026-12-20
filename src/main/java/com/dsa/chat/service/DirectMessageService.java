package com.dsa.chat.service;

import com.dsa.chat.domain.*;
import com.dsa.chat.repository.DirectMessageRepositoryImpl;
import com.dsa.chat.repository.DsaUserRepositoryImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class DirectMessageService {
    private static final int MAX_MESSAGE_LENGTH = 4000;
    @Autowired
    private DirectMessageRepositoryImpl directMessageRepository;

    @Autowired
    private DsaUserRepositoryImpl userRepository;

    @Transactional
    public DirectMessageAddUpdateResponse saveMessage(
            DirectMessageAddUpdateRequest request) {

        DirectMessageAddUpdateResponse response =
                new DirectMessageAddUpdateResponse();

        if (Objects.isNull(request)) {
            throw new IllegalArgumentException("Request cannot be null");
        }

        if (!validateUserId(request.getSenderId())) {
            throw new IllegalArgumentException("Sender does not exist");
        }

        if (!validateUserId(request.getReceiverId())) {
            throw new IllegalArgumentException("Receiver does not exist");
        }

        if (request.getSenderId() == request.getReceiverId()) {
            throw new IllegalArgumentException("Cannot send a message to yourself");
        }

        validateContent(request.getContent());

        DirectMessage directMessage = new DirectMessage();

        directMessage.setSenderId(request.getSenderId());
        directMessage.setReceiverId(request.getReceiverId());
        directMessage.setContent(request.getContent().trim());
        directMessage.setSentDatetime(LocalDateTime.now());

        long directMessageId = directMessageRepository.saveMessage(directMessage);

        if (directMessageId <= 0) {
            throw new IllegalStateException("Failed to save direct message");
        }

        directMessage.setDirectMessageId(directMessageId);

        response.setDirectMessage(directMessage);

        return response;
    }

    @Transactional(readOnly = true)
    public DirectMessageListResponse retrieveConversation(long senderId, long receiverId) {

        DirectMessageListResponse response = new DirectMessageListResponse();

        if (!validateUserId(senderId)) {
            throw new IllegalArgumentException("Sender does not exist");
        }

        if (!validateUserId(receiverId)) {
            throw new IllegalArgumentException("Receiver does not exist");
        }

        if (senderId == receiverId) {
            throw new IllegalArgumentException("Invalid conversation participants");
        }

        List<DirectMessage> msgList = directMessageRepository.retrieveConversation(senderId, receiverId);

        response.setList(msgList);

        return response;
    }

    @Transactional(readOnly = true)
    public DirectMessageListResponse retrieveUnreadMessages(long userId) {

        DirectMessageListResponse response = new DirectMessageListResponse();

        if (!validateUserId(userId)) {
            throw new IllegalArgumentException("User does not exist");
        }

        List<DirectMessage> msgList = directMessageRepository.retrieveUnreadMessages(userId);

        response.setList(msgList);

        return response;
    }

    @Transactional(readOnly = true)
    public int retrieveUnreadMessageCount(long userId) {

        if (!validateUserId(userId)) {
            throw new IllegalArgumentException("User does not exist");
        }

        return directMessageRepository.retrieveUnreadMessageCount(userId);
    }

    @Transactional
    public boolean markMessageAsRead(long directMessageId, long userId) {

        if (!validateUserId(userId)) {
            throw new IllegalArgumentException("User does not exist");
        }

        if (directMessageId <= 0) {
            throw new IllegalArgumentException("Invalid direct message ID");
        }

        int affectedRows = directMessageRepository.markMessageAsRead(directMessageId, userId);

        return affectedRows > 0;
    }

    @Transactional
    public int markConversationAsRead(long userId, long otherUserId) {

        if (!validateUserId(userId)) {
            throw new IllegalArgumentException("User does not exist");
        }

        if (!validateUserId(otherUserId)) {
            throw new IllegalArgumentException("Other user does not exist");
        }

        if (userId == otherUserId) {
            throw new IllegalArgumentException("Invalid conversation participants");
        }

        return directMessageRepository.markConversationAsRead(otherUserId, userId);
    }

    @Transactional
    public boolean deleteMessage(long directMessageId, long userId) {

        if (!validateUserId(userId)) {
            throw new IllegalArgumentException("User does not exist");
        }

        if (directMessageId <= 0) {
            throw new IllegalArgumentException("Invalid direct message ID");
        }

        int affectedRows = directMessageRepository.deleteMessage(directMessageId, userId);

        return affectedRows > 0;
    }

    @Transactional(readOnly = true)
    public DirectMessageConversationListResponse retrieveConversations(long userId) {

        DirectMessageConversationListResponse response =
                new DirectMessageConversationListResponse();

        if (!validateUserId(userId)) {
            throw new IllegalArgumentException("User does not exist");
        }

        List<DirectMessageConversation> conversationList =
                directMessageRepository.retrieveConversations(userId);

        response.setList(conversationList);

        return response;
    }

    public boolean validateUserId(long userId) {

        if (userId <= 0) {
            return false;
        }

        DsaUser user = userRepository.retrieveUserById(userId);

        return Objects.nonNull(user);
    }

    private void validateContent(String content) {

        if (Objects.isNull(content) || content.isBlank()) {
            throw new IllegalArgumentException("Message content cannot be empty");
        }

        if (content.trim().length() > MAX_MESSAGE_LENGTH) {
            throw new IllegalArgumentException("Message content cannot exceed 4000 characters");
        }
    }
}