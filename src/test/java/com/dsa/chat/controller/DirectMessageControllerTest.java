
package com.dsa.chat.controller;

import com.dsa.chat.domain.*;
import com.dsa.chat.repository.DsaUserRepositoryImpl;
import com.dsa.chat.service.DirectMessageService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DirectMessageControllerTest {

    @Mock
    private DirectMessageService directMessageService;

    @Mock
    private DsaUserRepositoryImpl userRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private DirectMessageController directMessageController;

    private static final long USER_ID = 1L;

    private static final long OTHER_USER_ID = 2L;

    private static final long DIRECT_MESSAGE_ID = 100L;

    private static final String USERNAME = "testuser";


    // =====================================================
    // SAVE MESSAGE
    // =====================================================

    @Test
    public void saveMessageTest() {

        mockAuthenticatedUser();

        DirectMessageAddUpdateRequest request =
                createRequest();

        DirectMessageAddUpdateResponse expected =
                new DirectMessageAddUpdateResponse();

        expected.setDirectMessage(createDirectMessage());

        when(directMessageService.saveMessage(request))
                .thenReturn(expected);

        DirectMessageAddUpdateResponse actual =
                directMessageController.saveMessage(
                        request,
                        authentication
                );

        assertNotNull(actual);
        assertSame(expected, actual);

        assertEquals(USER_ID, request.getSenderId());

        verify(directMessageService, times(1))
                .saveMessage(request);
    }


    @Test
    public void saveMessageOverrideSenderIdTest() {

        mockAuthenticatedUser();

        DirectMessageAddUpdateRequest request =
                createRequest();

        // Attempt to impersonate another user.
        request.setSenderId(999L);

        DirectMessageAddUpdateResponse expected =
                new DirectMessageAddUpdateResponse();

        when(directMessageService.saveMessage(request))
                .thenReturn(expected);

        DirectMessageAddUpdateResponse actual =
                directMessageController.saveMessage(
                        request,
                        authentication
                );

        assertSame(expected, actual);

        assertEquals(USER_ID, request.getSenderId());
        assertNotEquals(999L, request.getSenderId());

        verify(directMessageService).saveMessage(
                argThat(message ->
                        message.getSenderId() == USER_ID
                                && message.getReceiverId() == OTHER_USER_ID
                                && "Hello World".equals(message.getContent())
                )
        );
    }


    // =====================================================
    // RETRIEVE CONVERSATION
    // =====================================================

    @Test
    public void retrieveConversationTest() {

        mockAuthenticatedUser();

        DirectMessageListResponse expected =
                new DirectMessageListResponse();

        expected.setList(List.of(createDirectMessage()));

        when(directMessageService.retrieveConversation(
                USER_ID,
                OTHER_USER_ID
        )).thenReturn(expected);

        DirectMessageListResponse actual =
                directMessageController.retrieveConversation(
                        OTHER_USER_ID,
                        authentication
                );

        assertNotNull(actual);
        assertSame(expected, actual);
        assertEquals(1, actual.getList().size());

        verify(directMessageService, times(1))
                .retrieveConversation(
                        USER_ID,
                        OTHER_USER_ID
                );
    }


    @Test
    public void retrieveEmptyConversationTest() {

        mockAuthenticatedUser();

        DirectMessageListResponse expected =
                new DirectMessageListResponse();

        expected.setList(List.of());

        when(directMessageService.retrieveConversation(
                USER_ID,
                OTHER_USER_ID
        )).thenReturn(expected);

        DirectMessageListResponse actual =
                directMessageController.retrieveConversation(
                        OTHER_USER_ID,
                        authentication
                );

        assertNotNull(actual);
        assertTrue(actual.getList().isEmpty());

        verify(directMessageService)
                .retrieveConversation(USER_ID, OTHER_USER_ID);
    }


    // =====================================================
    // RETRIEVE UNREAD MESSAGES
    // =====================================================

    @Test
    public void retrieveUnreadMessagesTest() {

        mockAuthenticatedUser();

        DirectMessage unreadMessage = createDirectMessage();

        unreadMessage.setSenderId(OTHER_USER_ID);
        unreadMessage.setReceiverId(USER_ID);

        DirectMessageListResponse expected =
                new DirectMessageListResponse();

        expected.setList(List.of(unreadMessage));

        when(directMessageService.retrieveUnreadMessages(USER_ID))
                .thenReturn(expected);

        DirectMessageListResponse actual =
                directMessageController.retrieveUnreadMessages(
                        authentication
                );

        assertNotNull(actual);
        assertSame(expected, actual);
        assertEquals(1, actual.getList().size());

        verify(directMessageService, times(1))
                .retrieveUnreadMessages(USER_ID);
    }


    @Test
    public void retrieveEmptyUnreadMessagesTest() {

        mockAuthenticatedUser();

        DirectMessageListResponse expected =
                new DirectMessageListResponse();

        expected.setList(List.of());

        when(directMessageService.retrieveUnreadMessages(USER_ID))
                .thenReturn(expected);

        DirectMessageListResponse actual =
                directMessageController.retrieveUnreadMessages(
                        authentication
                );

        assertNotNull(actual);
        assertTrue(actual.getList().isEmpty());

        verify(directMessageService)
                .retrieveUnreadMessages(USER_ID);
    }


    // =====================================================
    // RETRIEVE UNREAD MESSAGE COUNT
    // =====================================================

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 5, 100})
    public void retrieveUnreadMessageCountTest(int expected) {

        mockAuthenticatedUser();

        when(directMessageService.retrieveUnreadMessageCount(USER_ID))
                .thenReturn(expected);

        int actual =
                directMessageController.retrieveUnreadMessageCount(
                        authentication
                );

        assertEquals(expected, actual);

        verify(directMessageService, times(1))
                .retrieveUnreadMessageCount(USER_ID);
    }


    // =====================================================
    // MARK MESSAGE AS READ
    // =====================================================

    @Test
    public void markMessageAsReadTest() {

        mockAuthenticatedUser();

        when(directMessageService.markMessageAsRead(
                DIRECT_MESSAGE_ID,
                USER_ID
        )).thenReturn(true);

        boolean actual =
                directMessageController.markMessageAsRead(
                        DIRECT_MESSAGE_ID,
                        authentication
                );

        assertTrue(actual);

        verify(directMessageService, times(1))
                .markMessageAsRead(
                        DIRECT_MESSAGE_ID,
                        USER_ID
                );
    }


    @Test
    public void markMessageAsReadFailedTest() {

        mockAuthenticatedUser();

        when(directMessageService.markMessageAsRead(
                DIRECT_MESSAGE_ID,
                USER_ID
        )).thenReturn(false);

        boolean actual =
                directMessageController.markMessageAsRead(
                        DIRECT_MESSAGE_ID,
                        authentication
                );

        assertFalse(actual);

        verify(directMessageService, times(1))
                .markMessageAsRead(
                        DIRECT_MESSAGE_ID,
                        USER_ID
                );
    }


    // =====================================================
    // MARK CONVERSATION AS READ
    // =====================================================

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 5})
    public void markConversationAsReadTest(int expected) {

        mockAuthenticatedUser();

        when(directMessageService.markConversationAsRead(
                USER_ID,
                OTHER_USER_ID
        )).thenReturn(expected);

        int actual =
                directMessageController.markConversationAsRead(
                        OTHER_USER_ID,
                        authentication
                );

        assertEquals(expected, actual);

        verify(directMessageService, times(1))
                .markConversationAsRead(
                        USER_ID,
                        OTHER_USER_ID
                );
    }


    // =====================================================
    // DELETE MESSAGE
    // =====================================================

    @Test
    public void deleteMessageTest() {

        mockAuthenticatedUser();

        when(directMessageService.deleteMessage(
                DIRECT_MESSAGE_ID,
                USER_ID
        )).thenReturn(true);

        boolean actual =
                directMessageController.deleteMessage(
                        DIRECT_MESSAGE_ID,
                        authentication
                );

        assertTrue(actual);

        verify(directMessageService, times(1))
                .deleteMessage(
                        DIRECT_MESSAGE_ID,
                        USER_ID
                );
    }


    @Test
    public void deleteMessageFailedTest() {

        mockAuthenticatedUser();

        when(directMessageService.deleteMessage(
                DIRECT_MESSAGE_ID,
                USER_ID
        )).thenReturn(false);

        boolean actual =
                directMessageController.deleteMessage(
                        DIRECT_MESSAGE_ID,
                        authentication
                );

        assertFalse(actual);

        verify(directMessageService, times(1))
                .deleteMessage(
                        DIRECT_MESSAGE_ID,
                        USER_ID
                );
    }


    // =====================================================
    // RETRIEVE CONVERSATIONS
    // =====================================================

    @Test
    public void retrieveConversationsTest() {

        mockAuthenticatedUser();

        DirectMessageConversation conversation =
                new DirectMessageConversation();

        conversation.setUserId(OTHER_USER_ID);
        conversation.setUsername("otheruser");
        conversation.setLastMessage("Hello World");
        conversation.setUnreadMessageCount(2);

        DirectMessageConversationListResponse expected =
                new DirectMessageConversationListResponse();

        expected.setList(List.of(conversation));

        when(directMessageService.retrieveConversations(USER_ID))
                .thenReturn(expected);

        DirectMessageConversationListResponse actual =
                directMessageController.retrieveConversations(
                        authentication
                );

        assertNotNull(actual);
        assertSame(expected, actual);
        assertEquals(1, actual.getList().size());

        verify(directMessageService, times(1))
                .retrieveConversations(USER_ID);
    }


    @Test
    public void retrieveEmptyConversationsTest() {

        mockAuthenticatedUser();

        DirectMessageConversationListResponse expected =
                new DirectMessageConversationListResponse();

        expected.setList(List.of());

        when(directMessageService.retrieveConversations(USER_ID))
                .thenReturn(expected);

        DirectMessageConversationListResponse actual =
                directMessageController.retrieveConversations(
                        authentication
                );

        assertNotNull(actual);
        assertTrue(actual.getList().isEmpty());

        verify(directMessageService)
                .retrieveConversations(USER_ID);
    }


    // =====================================================
    // AUTHENTICATION VALIDATION
    // =====================================================

    @Test
    public void nullAuthenticationTest() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> directMessageController
                        .retrieveConversations(null)
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatusCode()
        );

        assertEquals(
                "User is not authenticated",
                exception.getReason()
        );

        verifyNoInteractions(
                userRepository,
                directMessageService
        );
    }


    @Test
    public void unauthenticatedUserTest() {

        when(authentication.isAuthenticated())
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> directMessageController
                        .retrieveConversations(authentication)
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatusCode()
        );

        assertEquals(
                "User is not authenticated",
                exception.getReason()
        );

        verifyNoInteractions(
                userRepository,
                directMessageService
        );
    }


    @Test
    public void anonymousAuthenticationTest() {

        Authentication anonymousAuthentication =
                new AnonymousAuthenticationToken(
                        "anonymous-key",
                        "anonymousUser",
                        List.of(
                                new SimpleGrantedAuthority(
                                        "ROLE_ANONYMOUS"
                                )
                        )
                );

        assertTrue(anonymousAuthentication.isAuthenticated());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> directMessageController
                        .retrieveConversations(
                                anonymousAuthentication
                        )
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatusCode()
        );

        assertEquals(
                "User is not authenticated",
                exception.getReason()
        );

        verifyNoInteractions(
                userRepository,
                directMessageService
        );
    }


    @Test
    public void authenticatedUserNotFoundTest() {

        when(authentication.isAuthenticated())
                .thenReturn(true);

        when(authentication.getName())
                .thenReturn(USERNAME);

        when(userRepository.retrieveUserByUsername(USERNAME))
                .thenReturn(null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> directMessageController
                        .retrieveConversations(authentication)
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatusCode()
        );

        assertEquals(
                "Authenticated user does not exist",
                exception.getReason()
        );

        verify(userRepository, times(1))
                .retrieveUserByUsername(USERNAME);

        verifyNoInteractions(directMessageService);
    }


    // =====================================================
    // UNAUTHORIZED ENDPOINT ACCESS
    // =====================================================

    @Test
    public void saveMessageUnauthorizedTest() {

        assertUnauthorized(() ->
                directMessageController.saveMessage(
                        createRequest(),
                        null
                )
        );
    }


    @Test
    public void retrieveConversationUnauthorizedTest() {

        assertUnauthorized(() ->
                directMessageController.retrieveConversation(
                        OTHER_USER_ID,
                        null
                )
        );
    }


    @Test
    public void retrieveUnreadMessagesUnauthorizedTest() {

        assertUnauthorized(() ->
                directMessageController.retrieveUnreadMessages(null)
        );
    }


    @Test
    public void retrieveUnreadMessageCountUnauthorizedTest() {

        assertUnauthorized(() ->
                directMessageController.retrieveUnreadMessageCount(null)
        );
    }


    @Test
    public void markMessageAsReadUnauthorizedTest() {

        assertUnauthorized(() ->
                directMessageController.markMessageAsRead(
                        DIRECT_MESSAGE_ID,
                        null
                )
        );
    }


    @Test
    public void markConversationAsReadUnauthorizedTest() {

        assertUnauthorized(() ->
                directMessageController.markConversationAsRead(
                        OTHER_USER_ID,
                        null
                )
        );
    }


    @Test
    public void deleteMessageUnauthorizedTest() {

        assertUnauthorized(() ->
                directMessageController.deleteMessage(
                        DIRECT_MESSAGE_ID,
                        null
                )
        );
    }


    // =====================================================
    // SERVICE EXCEPTION HANDLING
    // =====================================================

    @Test
    public void saveMessageServiceExceptionTest() {

        mockAuthenticatedUser();

        DirectMessageAddUpdateRequest request =
                createRequest();

        when(directMessageService.saveMessage(request))
                .thenThrow(
                        new IllegalArgumentException(
                                "Message content cannot be empty"
                        )
                );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageController.saveMessage(
                        request,
                        authentication
                )
        );

        assertEquals(
                "Message content cannot be empty",
                exception.getMessage()
        );

        verify(directMessageService).saveMessage(request);
    }


    @Test
    public void retrieveConversationServiceExceptionTest() {

        mockAuthenticatedUser();

        when(directMessageService.retrieveConversation(
                USER_ID,
                OTHER_USER_ID
        )).thenThrow(
                new IllegalArgumentException(
                        "Receiver does not exist"
                )
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageController.retrieveConversation(
                        OTHER_USER_ID,
                        authentication
                )
        );

        assertEquals(
                "Receiver does not exist",
                exception.getMessage()
        );
    }


    @Test
    public void deleteMessageServiceExceptionTest() {

        mockAuthenticatedUser();

        when(directMessageService.deleteMessage(
                0L,
                USER_ID
        )).thenThrow(
                new IllegalArgumentException(
                        "Invalid direct message ID"
                )
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> directMessageController.deleteMessage(
                        0L,
                        authentication
                )
        );

        assertEquals(
                "Invalid direct message ID",
                exception.getMessage()
        );
    }


    // =====================================================
    // HELPER METHODS
    // =====================================================

    private void mockAuthenticatedUser() {

        DsaUser user = new DsaUser();

        user.setUserId(USER_ID);
        user.setUsername(USERNAME);

        when(authentication.isAuthenticated())
                .thenReturn(true);

        when(authentication.getName())
                .thenReturn(USERNAME);

        when(userRepository.retrieveUserByUsername(USERNAME))
                .thenReturn(user);
    }


    private DirectMessageAddUpdateRequest createRequest() {

        DirectMessageAddUpdateRequest request =
                new DirectMessageAddUpdateRequest();

        request.setSenderId(USER_ID);
        request.setReceiverId(OTHER_USER_ID);
        request.setContent("Hello World");

        return request;
    }


    private DirectMessage createDirectMessage() {

        DirectMessage directMessage = new DirectMessage();

        directMessage.setDirectMessageId(DIRECT_MESSAGE_ID);
        directMessage.setSenderId(USER_ID);
        directMessage.setReceiverId(OTHER_USER_ID);
        directMessage.setContent("Hello World");

        return directMessage;
    }


    private void assertUnauthorized(Runnable action) {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                action::run
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatusCode()
        );

        assertEquals(
                "User is not authenticated",
                exception.getReason()
        );

        verifyNoInteractions(
                userRepository,
                directMessageService
        );
    }
}
