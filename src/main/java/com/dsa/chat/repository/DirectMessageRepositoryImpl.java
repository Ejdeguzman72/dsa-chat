package com.dsa.chat.repository;

import com.dsa.chat.domain.DirectMessage;
import com.dsa.chat.domain.DirectMessageConversation;
import com.dsa.chat.domain.DirectMessageConversationMapper;
import com.dsa.chat.domain.DirectMessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DirectMessageRepositoryImpl implements DirectMessageRepository {
    private DirectMessageMapper directMessageMapper;
    private DirectMessageConversationMapper directMessageConversationMapper;
    private JdbcTemplate jdbcTemplate;
    public static final String SAVE_DIRECT_MESSAGE = "INSERT INTO DIRECT_MESSAGE (SENDER_ID,RECEIVER_ID,CONTENT,SENT_DATETIME,CREATE_TIME,LAST_UPDATE_TIME) " +
            "VALUES (?,?,?,?,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP) " +
            "RETURNING DIRECT_MESSAGE_ID";
    public static final String GET_CONVERSATION = "SELECT DIRECT_MESSAGE_ID,SENDER_ID,RECEIVER_ID,CONTENT,SENT_DATETIME,READ_DATETIME,CREATE_TIME,LAST_UPDATE_TIME " +
            "FROM DIRECT_MESSAGE " +
            " WHERE (SENDER_ID = ? AND RECEIVER_ID = ?) " +
            "OR " +
            "(SENDER_ID = ? AND RECEIVER_ID = ?) " +
            "ORDER BY " +
            "SENT_DATETIME DESC, " +
            "DIRECT_MESSAGE_ID DESC";
    public static final String GET_UNREAD_MESSAGES = "SELECT DIRECT_MESSAGE_ID,SENDER_ID,RECEIVER_ID,CONTENT,SENT_DATETIME,READ_DATETIME,CREATE_TIME,LAST_UPDATE_TIME " +
            "FROM DIRECT_MESSAGE WHERE RECEIVER_ID = ? AND READ_DATETIME IS NULL " +
            "ORDER BY SENT_DATETIME DESC,DIRECT_MESSAGE_ID DESC";
    public static final String GET_UNREAD_MESSAGE_COUNT = "SELECT COUNT(*) FROM DIRECT_MESSAGE WHERE RECEIVER_ID = ? AND READ_DATETIME IS NULL";
    public static final String MARK_MESSAGE_AS_READ = "UPDATE DIRECT_MESSAGE " +
            "SET READ_DATETIME = CURRENT_TIMESTAMP, LAST_UPDATE_TIME = CURRENT_TIMESTAMP " +
            "WHERE DIRECT_MESSAGE_ID = ? AND RECEIVER_ID = ? AND READ_DATETIME IS NULL";
    public static final String MARK_CONVERSATION_AS_READ = "UPDATE DIRECT_MESSAGE " +
            "SET READ_DATETIME = CURRENT_TIMESTAMP, LAST_UPDATE_TIME = CURRENT_TIMESTAMP " +
            "WHERE RECEIVER_ID = ? AND SENDER_ID = ? AND READ_DATETIME IS NULL";
    public static final String DELETE_DIRECT_MESSAGE = "DELETE FROM DIRECT_MESSAGE WHERE DIRECT_MESSAGE_ID = ? AND SENDER_ID = ?";
    private static final String GET_CONVERSATIONS =
            "WITH USER_MESSAGES AS ( " +
                    "    SELECT DM.*, " +
                    "           CASE " +
                    "               WHEN DM.SENDER_ID = ? THEN DM.RECEIVER_ID " +
                    "               ELSE DM.SENDER_ID " +
                    "           END AS OTHER_USER_ID " +
                    "    FROM DIRECT_MESSAGE DM " +
                    "    WHERE DM.SENDER_ID = ? OR DM.RECEIVER_ID = ? " +
                    "), " +
                    "RANKED_MESSAGES AS ( " +
                    "    SELECT UM.*, " +
                    "           ROW_NUMBER() OVER ( " +
                    "               PARTITION BY UM.OTHER_USER_ID " +
                    "               ORDER BY UM.SENT_DATETIME DESC, " +
                    "                        UM.DIRECT_MESSAGE_ID DESC " +
                    "           ) AS ROW_NUM, " +
                    "           COUNT(*) FILTER ( " +
                    "               WHERE UM.RECEIVER_ID = ? " +
                    "               AND UM.READ_DATETIME IS NULL " +
                    "           ) OVER ( " +
                    "               PARTITION BY UM.OTHER_USER_ID " +
                    "           ) AS UNREAD_MESSAGE_COUNT " +
                    "    FROM USER_MESSAGES UM " +
                    ") " +
                    "SELECT RM.OTHER_USER_ID AS USER_ID, " +
                    "       U.USERNAME, " +
                    "       RM.DIRECT_MESSAGE_ID AS LAST_MESSAGE_ID, " +
                    "       RM.CONTENT AS LAST_MESSAGE, " +
                    "       RM.SENDER_ID AS LAST_MESSAGE_SENDER_ID, " +
                    "       RM.SENT_DATETIME AS LAST_MESSAGE_DATETIME, " +
                    "       RM.UNREAD_MESSAGE_COUNT " +
                    "FROM RANKED_MESSAGES RM " +
                    "INNER JOIN DSA_USER U ON U.USER_ID = RM.OTHER_USER_ID " +
                    "WHERE RM.ROW_NUM = 1 " +
                    "ORDER BY RM.SENT_DATETIME DESC, RM.DIRECT_MESSAGE_ID DESC";
    @Autowired
    public DirectMessageRepositoryImpl(DirectMessageMapper directMessageMapper,
                                       DirectMessageConversationMapper directMessageConversationMapper,
                                       JdbcTemplate jdbcTemplate) {
        this.directMessageMapper = directMessageMapper;
        this.directMessageConversationMapper = directMessageConversationMapper;
        this.jdbcTemplate = jdbcTemplate;
    }
    @Override
    public long saveMessage(DirectMessage directMessage) {

        Long directMessageId = jdbcTemplate.queryForObject(
                SAVE_DIRECT_MESSAGE,
                Long.class,
                directMessage.getSenderId(),
                directMessage.getReceiverId(),
                directMessage.getContent(),
                directMessage.getSentDatetime()
        );

        if (directMessageId == null) {
            throw new IllegalStateException("Failed to generate direct message ID");
        }

        return directMessageId;
    }

    @Override
    public List<DirectMessage> retrieveConversation(long senderId, long receiverId) {
        return jdbcTemplate.query(GET_CONVERSATION,directMessageMapper,senderId,receiverId,receiverId,senderId);
    }

    @Override
    public List<DirectMessage> retrieveUnreadMessages(long userId) {
        return jdbcTemplate.query(GET_UNREAD_MESSAGES,directMessageMapper,userId);
    }

    @Override
    public int retrieveUnreadMessageCount(long userId) {
        Integer count = jdbcTemplate.queryForObject(GET_UNREAD_MESSAGE_COUNT,Integer.class,userId);

        return count != null ? count : 0;
    }

    @Override
    public int markMessageAsRead(long directMessageId, long userId) {
        return jdbcTemplate.update(MARK_MESSAGE_AS_READ,directMessageId,userId);
    }

    @Override
    public int markConversationAsRead(long senderId, long receiverId) {
        return jdbcTemplate.update(MARK_CONVERSATION_AS_READ,receiverId,senderId);
    }

    @Override
    public int deleteMessage(long directMessageId, long userId) {
        return jdbcTemplate.update(DELETE_DIRECT_MESSAGE,directMessageId,userId);
    }

    @Override
    public List<DirectMessageConversation> retrieveConversations(long userId) {

        return jdbcTemplate.query(
                GET_CONVERSATIONS,
                directMessageConversationMapper,
                userId,
                userId,
                userId,
                userId
        );
    }
}
