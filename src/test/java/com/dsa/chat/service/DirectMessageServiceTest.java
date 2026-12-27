
package com.dsa.chat.service;

import com.dsa.chat.domain.*;
import com.dsa.chat.repository.DirectMessageRepositoryImpl;
import com.dsa.chat.repository.DsaUserRepositoryImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DirectMessageServiceTest {

    @Mock
    private DirectMessageRepositoryImpl directMessageRepository;

    @Mock
    private DsaUserRepositoryImpl userRepository;

    @InjectMocks
    private DirectMessageService directMessageService;


    // =====================================================
    // SAVE MESSAGE
    // =====================================================

    @Test
    public void saveMessageTest() {

        DirectMessageAddUpdateRequest request =
                createRequest(1L, 2L, "  Hello World  ");

        mockValidUsers(1L, 2L);

        when(directMessageRepository.saveMessage(
                any(DirectMessage.class)
        )).thenReturn(100L);

        DirectMessageAddUpdateResponse response =
                directMessageService.saveMessage(request);

        assertNotNull(response);
        assertNotNull(response.getDirectMessage());

        DirectMessage actual = response.getDirectMessage();

        assertEquals(100L, actual.getDirectMessageId());
        assertEquals(1L, actual.getSenderId());
        assertEquals(2L, actual.getReceiverId());
        assertEquals("Hello World", actual.getContent());
        assertNotNull(actual.getSentDatetime());

        ArgumentCaptor<DirectMessage> captor =
                ArgumentCaptor.forClass(DirectMessage.class);

        verify(directMessageRepository, times(1))
                .saveMessage(captor.capture());

        DirectMessage savedMessage = captor.getValue();

        assertEquals(1L, savedMessage.getSenderId());
        assertEquals(2L, savedMessage.getReceiverId());
        assertEquals("Hello World", savedMessage.getContent());
        assertNotNull(savedMessage.getSentDatetime());
    }


    @Test
    public void saveMessageNullRequestTest() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.saveMessage(null)
        );

        assertEquals(
                "Request cannot be null",
                exception.getMessage()
        );

        verifyNoInteractions(
                userRepository,
                directMessageRepository
        );
    }


    @Test
    public void saveMessageInvalidSenderTest() {

        DirectMessageAddUpdateRequest request =
                createRequest(1L, 2L, "Hello");

        when(userRepository.retrieveUserById(1L))
                .thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.saveMessage(request)
        );

        assertEquals(
                "Sender does not exist",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    @Test
    public void saveMessageInvalidReceiverTest() {

        DirectMessageAddUpdateRequest request =
                createRequest(1L, 2L, "Hello");

        mockValidUsers(1L);

        when(userRepository.retrieveUserById(2L))
                .thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.saveMessage(request)
        );

        assertEquals(
                "Receiver does not exist",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    @Test
    public void saveMessageToSelfTest() {

        DirectMessageAddUpdateRequest request =
                createRequest(1L, 1L, "Hello");

        mockValidUsers(1L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.saveMessage(request)
        );

        assertEquals(
                "Cannot send a message to yourself",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    public void saveMessageInvalidContentTest(String content) {

        DirectMessageAddUpdateRequest request =
                createRequest(1L, 2L, content);

        mockValidUsers(1L, 2L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.saveMessage(request)
        );

        assertEquals(
                "Message content cannot be empty",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    @Test
    public void saveMessageExceedsMaximumLengthTest() {

        String content = "A".repeat(4001);

        DirectMessageAddUpdateRequest request =
                createRequest(1L, 2L, content);

        mockValidUsers(1L, 2L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.saveMessage(request)
        );

        assertEquals(
                "Message content cannot exceed 4000 characters",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    @Test
    public void saveMessageMaximumLengthTest() {

        String content = "A".repeat(4000);

        DirectMessageAddUpdateRequest request =
                createRequest(1L, 2L, " " + content + " ");

        mockValidUsers(1L, 2L);

        when(directMessageRepository.saveMessage(
                any(DirectMessage.class)
        )).thenReturn(100L);

        DirectMessageAddUpdateResponse response =
                directMessageService.saveMessage(request);

        assertEquals(
                content,
                response.getDirectMessage().getContent()
        );

        assertEquals(
                4000,
                response.getDirectMessage().getContent().length()
        );
    }


    @ParameterizedTest
    @ValueSource(longs = {0L, -1L})
    public void saveMessageFailedTest(long generatedId) {

        DirectMessageAddUpdateRequest request =
                createRequest(1L, 2L, "Hello");

        mockValidUsers(1L, 2L);

        when(directMessageRepository.saveMessage(
                any(DirectMessage.class)
        )).thenReturn(generatedId);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> directMessageService.saveMessage(request)
        );

        assertEquals(
                "Failed to save direct message",
                exception.getMessage()
        );

        verify(directMessageRepository, times(1))
                .saveMessage(any(DirectMessage.class));
    }


    // =====================================================
    // RETRIEVE CONVERSATION
    // =====================================================

    @Test
    public void retrieveConversationTest() {

        mockValidUsers(1L, 2L);

        List<DirectMessage> expected =
                List.of(createDirectMessage());

        when(directMessageRepository.retrieveConversation(
                1L, 2L
        )).thenReturn(expected);

        DirectMessageListResponse response =
                directMessageService.retrieveConversation(
                        1L, 2L
                );

        assertNotNull(response);
        assertEquals(expected, response.getList());

        verify(directMessageRepository, times(1))
                .retrieveConversation(1L, 2L);
    }


    @Test
    public void retrieveEmptyConversationTest() {

        mockValidUsers(1L, 2L);

        when(directMessageRepository.retrieveConversation(
                1L, 2L
        )).thenReturn(List.of());

        DirectMessageListResponse response =
                directMessageService.retrieveConversation(
                        1L, 2L
                );

        assertNotNull(response.getList());
        assertTrue(response.getList().isEmpty());
    }


    @Test
    public void retrieveConversationInvalidSenderTest() {

        when(userRepository.retrieveUserById(1L))
                .thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.retrieveConversation(
                        1L, 2L
                )
        );

        assertEquals(
                "Sender does not exist",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    @Test
    public void retrieveConversationInvalidReceiverTest() {

        mockValidUsers(1L);

        when(userRepository.retrieveUserById(2L))
                .thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.retrieveConversation(
                        1L, 2L
                )
        );

        assertEquals(
                "Receiver does not exist",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    @Test
    public void retrieveConversationSameUserTest() {

        mockValidUsers(1L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.retrieveConversation(
                        1L, 1L
                )
        );

        assertEquals(
                "Invalid conversation participants",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    // =====================================================
    // RETRIEVE UNREAD MESSAGES
    // =====================================================

    @Test
    public void retrieveUnreadMessagesTest() {

        mockValidUsers(2L);

        List<DirectMessage> expected =
                List.of(createDirectMessage());

        when(directMessageRepository.retrieveUnreadMessages(2L))
                .thenReturn(expected);

        DirectMessageListResponse response =
                directMessageService.retrieveUnreadMessages(2L);

        assertNotNull(response);
        assertEquals(expected, response.getList());

        verify(directMessageRepository, times(1))
                .retrieveUnreadMessages(2L);
    }


    @Test
    public void retrieveEmptyUnreadMessagesTest() {

        mockValidUsers(2L);

        when(directMessageRepository.retrieveUnreadMessages(2L))
                .thenReturn(List.of());

        DirectMessageListResponse response =
                directMessageService.retrieveUnreadMessages(2L);

        assertNotNull(response.getList());
        assertTrue(response.getList().isEmpty());
    }


    @Test
    public void retrieveUnreadMessagesInvalidUserTest() {

        when(userRepository.retrieveUserById(2L))
                .thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.retrieveUnreadMessages(2L)
        );

        assertEquals(
                "User does not exist",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    // =====================================================
    // RETRIEVE UNREAD MESSAGE COUNT
    // =====================================================

    @ParameterizedTest
    @ValueSource(ints = {0, 5})
    public void retrieveUnreadMessageCountTest(int expected) {

        mockValidUsers(2L);

        when(directMessageRepository.retrieveUnreadMessageCount(2L))
                .thenReturn(expected);

        int actual =
                directMessageService.retrieveUnreadMessageCount(2L);

        assertEquals(expected, actual);

        verify(directMessageRepository, times(1))
                .retrieveUnreadMessageCount(2L);
    }


    @Test
    public void retrieveUnreadMessageCountInvalidUserTest() {

        when(userRepository.retrieveUserById(2L))
                .thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService
                        .retrieveUnreadMessageCount(2L)
        );

        assertEquals(
                "User does not exist",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    // =====================================================
    // MARK MESSAGE AS READ
    // =====================================================

    @Test
    public void markMessageAsReadTest() {

        mockValidUsers(2L);

        when(directMessageRepository.markMessageAsRead(
                100L, 2L
        )).thenReturn(1);

        boolean actual =
                directMessageService.markMessageAsRead(
                        100L, 2L
                );

        assertTrue(actual);

        verify(directMessageRepository, times(1))
                .markMessageAsRead(100L, 2L);
    }


    @Test
    public void markMessageAsReadNoRowsUpdatedTest() {

        mockValidUsers(2L);

        when(directMessageRepository.markMessageAsRead(
                100L, 2L
        )).thenReturn(0);

        boolean actual =
                directMessageService.markMessageAsRead(
                        100L, 2L
                );

        assertFalse(actual);
    }


    @Test
    public void markMessageAsReadInvalidUserTest() {

        when(userRepository.retrieveUserById(2L))
                .thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.markMessageAsRead(
                        100L, 2L
                )
        );

        assertEquals(
                "User does not exist",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    @ParameterizedTest
    @ValueSource(longs = {0L, -1L})
    public void markMessageAsReadInvalidMessageIdTest(
            long directMessageId
    ) {

        mockValidUsers(2L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.markMessageAsRead(
                        directMessageId, 2L
                )
        );

        assertEquals(
                "Invalid direct message ID",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    // =====================================================
    // MARK CONVERSATION AS READ
    // =====================================================

    @ParameterizedTest
    @ValueSource(ints = {0, 5})
    public void markConversationAsReadTest(int expected) {

        long userId = 2L;
        long otherUserId = 1L;

        mockValidUsers(userId, otherUserId);

        when(directMessageRepository.markConversationAsRead(
                otherUserId,
                userId
        )).thenReturn(expected);

        int actual =
                directMessageService.markConversationAsRead(
                        userId,
                        otherUserId
                );

        assertEquals(expected, actual);

        verify(directMessageRepository, times(1))
                .markConversationAsRead(
                        otherUserId,
                        userId
                );
    }


    @Test
    public void markConversationAsReadInvalidUserTest() {

        when(userRepository.retrieveUserById(2L))
                .thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.markConversationAsRead(
                        2L, 1L
                )
        );

        assertEquals(
                "User does not exist",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    @Test
    public void markConversationAsReadInvalidOtherUserTest() {

        mockValidUsers(2L);

        when(userRepository.retrieveUserById(1L))
                .thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.markConversationAsRead(
                        2L, 1L
                )
        );

        assertEquals(
                "Other user does not exist",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    @Test
    public void markConversationAsReadSameUserTest() {

        mockValidUsers(1L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.markConversationAsRead(
                        1L, 1L
                )
        );

        assertEquals(
                "Invalid conversation participants",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    // =====================================================
    // DELETE MESSAGE
    // =====================================================

    @Test
    public void deleteMessageTest() {

        mockValidUsers(1L);

        when(directMessageRepository.deleteMessage(
                100L, 1L
        )).thenReturn(1);

        boolean actual =
                directMessageService.deleteMessage(
                        100L, 1L
                );

        assertTrue(actual);

        verify(directMessageRepository, times(1))
                .deleteMessage(100L, 1L);
    }


    @Test
    public void deleteMessageNoRowsDeletedTest() {

        mockValidUsers(1L);

        when(directMessageRepository.deleteMessage(
                100L, 1L
        )).thenReturn(0);

        boolean actual =
                directMessageService.deleteMessage(
                        100L, 1L
                );

        assertFalse(actual);
    }


    @Test
    public void deleteMessageInvalidUserTest() {

        when(userRepository.retrieveUserById(1L))
                .thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.deleteMessage(
                        100L, 1L
                )
        );

        assertEquals(
                "User does not exist",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    @ParameterizedTest
    @ValueSource(longs = {0L, -1L})
    public void deleteMessageInvalidMessageIdTest(
            long directMessageId
    ) {

        mockValidUsers(1L);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.deleteMessage(
                        directMessageId, 1L
                )
        );

        assertEquals(
                "Invalid direct message ID",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    // =====================================================
    // RETRIEVE CONVERSATIONS
    // =====================================================

    @Test
    public void retrieveConversationsTest() {

        mockValidUsers(1L);

        DirectMessageConversation conversation =
                new DirectMessageConversation();

        conversation.setUserId(2L);
        conversation.setUsername("testuser");
        conversation.setLastMessage("Hello");
        conversation.setUnreadMessageCount(2);

        List<DirectMessageConversation> expected =
                List.of(conversation);

        when(directMessageRepository.retrieveConversations(1L))
                .thenReturn(expected);

        DirectMessageConversationListResponse response =
                directMessageService.retrieveConversations(1L);

        assertNotNull(response);
        assertEquals(expected, response.getList());

        verify(directMessageRepository, times(1))
                .retrieveConversations(1L);
    }


    @Test
    public void retrieveEmptyConversationsTest() {

        mockValidUsers(1L);

        when(directMessageRepository.retrieveConversations(1L))
                .thenReturn(List.of());

        DirectMessageConversationListResponse response =
                directMessageService.retrieveConversations(1L);

        assertNotNull(response.getList());
        assertTrue(response.getList().isEmpty());
    }


    @Test
    public void retrieveConversationsInvalidUserTest() {

        when(userRepository.retrieveUserById(1L))
                .thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageService.retrieveConversations(1L)
        );

        assertEquals(
                "User does not exist",
                exception.getMessage()
        );

        verifyNoInteractions(directMessageRepository);
    }


    // =====================================================
    // VALIDATE USER ID
    // =====================================================

    @Test
    public void validateUserIdTest() {

        mockValidUsers(1L);

        boolean actual =
                directMessageService.validateUserId(1L);

        assertTrue(actual);

        verify(userRepository, times(1))
                .retrieveUserById(1L);
    }


    @Test
    public void validateUserIdNotFoundTest() {

        when(userRepository.retrieveUserById(1L))
                .thenReturn(null);

        boolean actual =
                directMessageService.validateUserId(1L);

        assertFalse(actual);

        verify(userRepository, times(1))
                .retrieveUserById(1L);
    }


    @ParameterizedTest
    @ValueSource(longs = {0L, -1L})
    public void validateInvalidUserIdTest(long userId) {

        boolean actual =
                directMessageService.validateUserId(userId);

        assertFalse(actual);

        verifyNoInteractions(userRepository);
    }


    // =====================================================
    // TEST DATA AND HELPER METHODS
    // =====================================================

    private void mockValidUsers(long... userIds) {

        for (long userId : userIds) {

            DsaUser user = new DsaUser();

            when(userRepository.retrieveUserById(userId))
                    .thenReturn(user);
        }
    }


    private DirectMessageAddUpdateRequest createRequest(
            long senderId,
            long receiverId,
            String content
    ) {

        DirectMessageAddUpdateRequest request =
                new DirectMessageAddUpdateRequest();

        request.setSenderId(senderId);
        request.setReceiverId(receiverId);
        request.setContent(content);

        return request;
    }


    private DirectMessage createDirectMessage() {

        DirectMessage directMessage = new DirectMessage();

        directMessage.setDirectMessageId(100L);
        directMessage.setSenderId(1L);
        directMessage.setReceiverId(2L);
        directMessage.setContent("Hello");

        return directMessage;
    }
}
