
package com.dsa.chat.repository;

import com.dsa.chat.domain.DirectMessage;
import com.dsa.chat.domain.DirectMessageConversation;
import com.dsa.chat.domain.DirectMessageConversationMapper;
import com.dsa.chat.domain.DirectMessageMapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static com.dsa.chat.repository.DirectMessageRepositoryImpl.*;

@ExtendWith(MockitoExtension.class)
public class DirectMessageRepositoryImplTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private DirectMessageMapper directMessageMapper;

    @Mock
    private DirectMessageConversationMapper directMessageConversationMapper;

    @InjectMocks
    private DirectMessageRepositoryImpl directMessageRepository;


    // =====================================================
    // SAVE DIRECT MESSAGE
    // =====================================================

    @Test
    public void saveMessageTest() {

        DirectMessage directMessage = createDirectMessage();

        long expected = 100L;

        when(jdbcTemplate.queryForObject(
                eq(SAVE_DIRECT_MESSAGE),
                eq(Long.class),
                eq(directMessage.getSenderId()),
                eq(directMessage.getReceiverId()),
                eq(directMessage.getContent()),
                eq(directMessage.getSentDatetime())
        )).thenReturn(expected);

        long actual =
                directMessageRepository.saveMessage(directMessage);

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).queryForObject(
                SAVE_DIRECT_MESSAGE,
                Long.class,
                directMessage.getSenderId(),
                directMessage.getReceiverId(),
                directMessage.getContent(),
                directMessage.getSentDatetime()
        );
    }


    @Test
    public void saveMessageNullIdTest() {

        DirectMessage directMessage = createDirectMessage();

        when(jdbcTemplate.queryForObject(
                eq(SAVE_DIRECT_MESSAGE),
                eq(Long.class),
                eq(directMessage.getSenderId()),
                eq(directMessage.getReceiverId()),
                eq(directMessage.getContent()),
                eq(directMessage.getSentDatetime())
        )).thenReturn(null);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> directMessageRepository.saveMessage(directMessage)
        );

        assertEquals(
                "Failed to generate direct message ID",
                exception.getMessage()
        );
    }


    // =====================================================
    // RETRIEVE CONVERSATION
    // =====================================================

    @Test
    public void retrieveConversationTest() {

        long senderId = 1L;
        long receiverId = 2L;

        List<DirectMessage> expected =
                List.of(createDirectMessage());

        when(jdbcTemplate.query(
                eq(GET_CONVERSATION),
                eq(directMessageMapper),
                eq(senderId),
                eq(receiverId),
                eq(receiverId),
                eq(senderId)
        )).thenReturn(expected);

        List<DirectMessage> actual =
                directMessageRepository.retrieveConversation(
                        senderId,
                        receiverId
                );

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).query(
                GET_CONVERSATION,
                directMessageMapper,
                senderId,
                receiverId,
                receiverId,
                senderId
        );
    }


    @Test
    public void retrieveEmptyConversationTest() {

        long senderId = 1L;
        long receiverId = 2L;

        when(jdbcTemplate.query(
                eq(GET_CONVERSATION),
                eq(directMessageMapper),
                eq(senderId),
                eq(receiverId),
                eq(receiverId),
                eq(senderId)
        )).thenReturn(List.of());

        List<DirectMessage> actual =
                directMessageRepository.retrieveConversation(
                        senderId,
                        receiverId
                );

        assertNotNull(actual);
        assertTrue(actual.isEmpty());
    }


    // =====================================================
    // RETRIEVE UNREAD MESSAGES
    // =====================================================

    @Test
    public void retrieveUnreadMessagesTest() {

        long userId = 2L;

        List<DirectMessage> expected =
                List.of(createDirectMessage());

        when(jdbcTemplate.query(
                eq(GET_UNREAD_MESSAGES),
                eq(directMessageMapper),
                eq(userId)
        )).thenReturn(expected);

        List<DirectMessage> actual =
                directMessageRepository.retrieveUnreadMessages(userId);

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).query(
                GET_UNREAD_MESSAGES,
                directMessageMapper,
                userId
        );
    }


    @Test
    public void retrieveEmptyUnreadMessagesTest() {

        long userId = 2L;

        when(jdbcTemplate.query(
                eq(GET_UNREAD_MESSAGES),
                eq(directMessageMapper),
                eq(userId)
        )).thenReturn(List.of());

        List<DirectMessage> actual =
                directMessageRepository.retrieveUnreadMessages(userId);

        assertNotNull(actual);
        assertTrue(actual.isEmpty());
    }


    // =====================================================
    // RETRIEVE UNREAD MESSAGE COUNT
    // =====================================================

    @Test
    public void retrieveUnreadMessageCountTest() {

        long userId = 2L;

        int expected = 5;

        when(jdbcTemplate.queryForObject(
                eq(GET_UNREAD_MESSAGE_COUNT),
                eq(Integer.class),
                eq(userId)
        )).thenReturn(expected);

        int actual =
                directMessageRepository.retrieveUnreadMessageCount(userId);

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).queryForObject(
                GET_UNREAD_MESSAGE_COUNT,
                Integer.class,
                userId
        );
    }


    @Test
    public void retrieveZeroUnreadMessageCountTest() {

        long userId = 2L;

        when(jdbcTemplate.queryForObject(
                eq(GET_UNREAD_MESSAGE_COUNT),
                eq(Integer.class),
                eq(userId)
        )).thenReturn(0);

        int actual =
                directMessageRepository.retrieveUnreadMessageCount(userId);

        assertEquals(0, actual);
    }


    @Test
    public void retrieveNullUnreadMessageCountTest() {

        long userId = 2L;

        when(jdbcTemplate.queryForObject(
                eq(GET_UNREAD_MESSAGE_COUNT),
                eq(Integer.class),
                eq(userId)
        )).thenReturn(null);

        int actual =
                directMessageRepository.retrieveUnreadMessageCount(userId);

        assertEquals(0, actual);
    }


    // =====================================================
    // MARK MESSAGE AS READ
    // =====================================================

    @Test
    public void markMessageAsReadTest() {

        long directMessageId = 100L;
        long userId = 2L;

        int expected = 1;

        when(jdbcTemplate.update(
                eq(MARK_MESSAGE_AS_READ),
                eq(directMessageId),
                eq(userId)
        )).thenReturn(expected);

        int actual =
                directMessageRepository.markMessageAsRead(
                        directMessageId,
                        userId
                );

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).update(
                MARK_MESSAGE_AS_READ,
                directMessageId,
                userId
        );
    }


    @Test
    public void markMessageAsReadNoRowsUpdatedTest() {

        long directMessageId = 100L;
        long userId = 2L;

        when(jdbcTemplate.update(
                eq(MARK_MESSAGE_AS_READ),
                eq(directMessageId),
                eq(userId)
        )).thenReturn(0);

        int actual =
                directMessageRepository.markMessageAsRead(
                        directMessageId,
                        userId
                );

        assertEquals(0, actual);
    }


    // =====================================================
    // MARK CONVERSATION AS READ
    // =====================================================

    @Test
    public void markConversationAsReadTest() {

        long senderId = 1L;
        long receiverId = 2L;

        int expected = 5;

        when(jdbcTemplate.update(
                eq(MARK_CONVERSATION_AS_READ),
                eq(receiverId),
                eq(senderId)
        )).thenReturn(expected);

        int actual =
                directMessageRepository.markConversationAsRead(
                        senderId,
                        receiverId
                );

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).update(
                MARK_CONVERSATION_AS_READ,
                receiverId,
                senderId
        );
    }


    @Test
    public void markConversationAsReadNoRowsUpdatedTest() {

        long senderId = 1L;
        long receiverId = 2L;

        when(jdbcTemplate.update(
                eq(MARK_CONVERSATION_AS_READ),
                eq(receiverId),
                eq(senderId)
        )).thenReturn(0);

        int actual =
                directMessageRepository.markConversationAsRead(
                        senderId,
                        receiverId
                );

        assertEquals(0, actual);
    }


    // =====================================================
    // DELETE MESSAGE
    // =====================================================

    @Test
    public void deleteMessageTest() {

        long directMessageId = 100L;
        long userId = 1L;

        int expected = 1;

        when(jdbcTemplate.update(
                eq(DELETE_DIRECT_MESSAGE),
                eq(directMessageId),
                eq(userId)
        )).thenReturn(expected);

        int actual =
                directMessageRepository.deleteMessage(
                        directMessageId,
                        userId
                );

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).update(
                DELETE_DIRECT_MESSAGE,
                directMessageId,
                userId
        );
    }


    @Test
    public void deleteMessageNoRowsDeletedTest() {

        long directMessageId = 100L;
        long userId = 1L;

        when(jdbcTemplate.update(
                eq(DELETE_DIRECT_MESSAGE),
                eq(directMessageId),
                eq(userId)
        )).thenReturn(0);

        int actual =
                directMessageRepository.deleteMessage(
                        directMessageId,
                        userId
                );

        assertEquals(0, actual);
    }


    // =====================================================
    // RETRIEVE CONVERSATIONS
    // =====================================================

    @Test
    public void retrieveConversationsTest() {

        long userId = 1L;

        DirectMessageConversation conversation =
                new DirectMessageConversation();

        conversation.setUserId(2L);
        conversation.setUsername("testuser");
        conversation.setLastMessageId(100L);
        conversation.setLastMessage("Hello");
        conversation.setLastMessageSenderId(1L);
        conversation.setLastMessageDatetime(
                LocalDateTime.of(2026, 12, 27, 12, 0)
        );
        conversation.setUnreadMessageCount(0);

        List<DirectMessageConversation> expected =
                List.of(conversation);

        when(jdbcTemplate.query(
                anyString(),
                eq(directMessageConversationMapper),
                eq(userId),
                eq(userId),
                eq(userId),
                eq(userId)
        )).thenReturn(expected);

        List<DirectMessageConversation> actual =
                directMessageRepository.retrieveConversations(userId);

        assertEquals(expected, actual);

        verify(jdbcTemplate, times(1)).query(
                anyString(),
                eq(directMessageConversationMapper),
                eq(userId),
                eq(userId),
                eq(userId),
                eq(userId)
        );
    }


    @Test
    public void retrieveEmptyConversationsTest() {

        long userId = 1L;

        when(jdbcTemplate.query(
                anyString(),
                eq(directMessageConversationMapper),
                eq(userId),
                eq(userId),
                eq(userId),
                eq(userId)
        )).thenReturn(List.of());

        List<DirectMessageConversation> actual =
                directMessageRepository.retrieveConversations(userId);

        assertNotNull(actual);
        assertTrue(actual.isEmpty());
    }


    // =====================================================
    // TEST DATA
    // =====================================================

    private DirectMessage createDirectMessage() {

        DirectMessage directMessage = new DirectMessage();

        directMessage.setDirectMessageId(100L);
        directMessage.setSenderId(1L);
        directMessage.setReceiverId(2L);
        directMessage.setContent("Hello");

        directMessage.setSentDatetime(
                LocalDateTime.of(2026, 12, 27, 12, 0)
        );

        return directMessage;
    }

}
