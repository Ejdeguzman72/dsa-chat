package com.dsa.chat.repository;

import com.dsa.chat.domain.DirectMessage;

import java.util.List;

public interface DirectMessageRepository {
    int saveDirectMessage(DirectMessage directMessage);
    List<DirectMessage> retrieveConversion(long senderId, long receiverId);
    List<DirectMessage> retrieveUnreadMessages(long userId);
    List<DirectMessage> retrieveUnreadMessageCount(long userId);
    int markMessageAsRead(long directMessageId, long userId);
    int markConversationAsRead(long senderId,long receiverId);
    int deleteMessage(long directMessageId,long userId);
}
