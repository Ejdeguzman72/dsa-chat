package com.dsa.chat.repository;

import com.dsa.chat.domain.DirectMessage;
import com.dsa.chat.domain.DirectMessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DirectMessageRepositoryImpl implements DirectMessageRepository {
    private DirectMessageMapper directMessageMapper;
    private JdbcTemplate jdbcTemplate;
    public static final String SAVE_DIRECT_MESSAGE = "INSERT INTO DIRECT_MESSAGE (SENDER_ID,RECEIVER_ID,CONTENT,SENT_DATETIME,CREATE_TIME,LAST_UPDATE_TIME) " +
            "VALUES (?,?,?,?,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)";
    public static final String GET_CONVERSATION = "SELECT SENDER_ID,RECEIVER_ID,CONTENT,SENT_DATETIME,CREATE_TIME,LAST_UPDATE_TIME " +
            "FROM DIRECT_MESSAGE " +
            "ORDER BY SENT_DATETIME DESC";
    public static final String GET_UNREAD_MESSAGE_COUNT = "SELECT COUNT(*) FROM DIRECT_MESSAGE WHERE RECEIVER_ID = ? AND READ_DATETIME IS NULL";
    public static final String MARK_MESSAGE_AS_READ = "UPDATE DIRECT_MESSAGE " +
            "SET READ_DATETINE = CURRENT_TIMESTAMP, LAST_UPDATE_TIME = CURRENT_TIMESTAMP " +
            "WHERE DIRECT_MESSAGE_ID = ? AND RECEIVER_ID = ? AND SENDER_ID = ?";
    public static final String MARK_CONVERSATION_AS_READ = "UPDATE DIRECT_MESSAGE " +
            "SET READ_DATETIME = CURRENT_TIMESTAMP, LAST_UPDATE_TIME = CURRENT_TIMESTAMP " +
            "WHERE RECEIVER_ID = ? AND SENDER_ID = ? AND READ_DATETIME IS NULL";
    public static final String DELETE_DIRECT_MESSAGE = "DELETE FROM DIRECT_MESSAGE WHERE DIRECT_MESSAGE_ID = ? AND SENDER_ID = ?";
    @Autowired
    public DirectMessageRepositoryImpl(DirectMessageMapper directMessageMapper,JdbcTemplate jdbcTemplate) {
        this.directMessageMapper = directMessageMapper;
        this.jdbcTemplate = jdbcTemplate;
    }
    @Override
    public int saveDirectMessage(DirectMessage directMessage) {
        return 0;
    }

    @Override
    public List<DirectMessage> retrieveConversion(long senderId, long receiverId) {
        return null;
    }

    @Override
    public List<DirectMessage> retrieveUnreadMessages(long userId) {
        return null;
    }

    @Override
    public List<DirectMessage> retrieveUnreadMessageCount(long userId) {
        return null;
    }

    @Override
    public int markMessageAsRead(long directMessageId, long userId) {
        return 0;
    }

    @Override
    public int markConversationAsRead(long senderId, long receiverId) {
        return jdbcTemplate.update(MARK_CONVERSATION_AS_READ,receiverId,senderId);
    }

    @Override
    public int deleteMessage(long directMessageId, long userId) {
        return jdbcTemplate.update(DELETE_DIRECT_MESSAGE,directMessageId,userId);
    }
}
