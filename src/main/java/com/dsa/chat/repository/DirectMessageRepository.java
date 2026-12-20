package com.dsa.chat.repository;

import com.dsa.chat.domain.DirectMessage;
import com.dsa.chat.domain.DirectMessageConversation;

import java.util.List;

public interface DirectMessageRepository {
    long saveMessage(DirectMessage directMessage);
    List<DirectMessage> retrieveConversation(long senderId, long receiverId);
    List<DirectMessage> retrieveUnreadMessages(long userId);
    int retrieveUnreadMessageCount(long userId);
    int markMessageAsRead(long directMessageId, long userId);
    int markConversationAsRead(long senderId,long receiverId);
    int deleteMessage(long directMessageId,long userId);
    List<DirectMessageConversation> retrieveConversations(long userId);
}
