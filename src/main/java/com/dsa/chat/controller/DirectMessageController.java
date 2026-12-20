package com.dsa.chat.controller;

import com.dsa.chat.domain.*;
import com.dsa.chat.repository.DsaUserRepositoryImpl;
import com.dsa.chat.service.DirectMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

@RestController
public class DirectMessageController {
    @Autowired
    private DirectMessageService directMessageService;
    @Autowired
    private DsaUserRepositoryImpl userRepository;
    @PostMapping(UriConstants.SEND_DIRECT_MESSAGE)
    public DirectMessageAddUpdateResponse saveMessage(@RequestBody DirectMessageAddUpdateRequest request, Authentication authentication) {

        long userId = retrieveAuthenticatedUserId(authentication);

        request.setSenderId(userId);

        return directMessageService.saveMessage(request);
    }

    @GetMapping(UriConstants.GET_DIRECT_MESSAGE_CONVERSATION)
    public DirectMessageListResponse retrieveConversation(
            @PathVariable("otherUserId") long otherUserId,
            Authentication authentication) {

        long userId = retrieveAuthenticatedUserId(authentication);

        return directMessageService.retrieveConversation(userId, otherUserId);
    }

    @GetMapping(UriConstants.GET_UNREAD_DIRECT_MESSAGES)
    public DirectMessageListResponse retrieveUnreadMessages(
            Authentication authentication) {

        long userId = retrieveAuthenticatedUserId(authentication);

        return directMessageService.retrieveUnreadMessages(userId);
    }

    @GetMapping(UriConstants.GET_UNREAD_DIRECT_MESSAGE_COUNT)
    public int retrieveUnreadMessageCount(Authentication authentication) {

        long userId = retrieveAuthenticatedUserId(authentication);

        return directMessageService.retrieveUnreadMessageCount(userId);
    }

    @PatchMapping(UriConstants.MARK_DIRECT_MESSAGE_AS_READ)
    public boolean markMessageAsRead(
            @PathVariable("directMessageId") long directMessageId,
            Authentication authentication) {

        long userId = retrieveAuthenticatedUserId(authentication);

        return directMessageService.markMessageAsRead(directMessageId, userId);
    }

    @PatchMapping(UriConstants.MARK_DIRECT_MESSAGE_CONVERSATION_AS_READ)
    public int markConversationAsRead(
            @PathVariable("otherUserId") long otherUserId,
            Authentication authentication) {

        long userId = retrieveAuthenticatedUserId(authentication);

        return directMessageService.markConversationAsRead(userId, otherUserId);
    }

    @DeleteMapping(UriConstants.DELETE_DIRECT_MESSAGE)
    public boolean deleteMessage(
            @PathVariable("directMessageId") long directMessageId,
            Authentication authentication) {

        long userId = retrieveAuthenticatedUserId(authentication);

        return directMessageService.deleteMessage(directMessageId, userId);
    }

    private long retrieveAuthenticatedUserId(Authentication authentication) {

        if (Objects.isNull(authentication)
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not authenticated"
            );
        }

        String username = authentication.getName();

        DsaUser user = userRepository.retrieveUserByUsername(username);

        if (Objects.isNull(user)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authenticated user does not exist"
            );
        }

        return user.getUserId();
    }

    @GetMapping(UriConstants.GET_DIRECT_MESSAGE_CONVERSATIONS)
    public DirectMessageConversationListResponse retrieveConversations(
            Authentication authentication) {

        long userId = retrieveAuthenticatedUserId(authentication);

        return directMessageService.retrieveConversations(userId);
    }
}