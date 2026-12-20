package com.dsa.chat.domain;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

@Component
public class DirectMessageConversationMapper implements RowMapper<DirectMessageConversation> {

    @Override
    public DirectMessageConversation mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        DirectMessageConversation conversation =
                new DirectMessageConversation();

        conversation.setUserId(rs.getLong("USER_ID"));
        conversation.setUsername(rs.getString("USERNAME"));
        conversation.setLastMessageId(rs.getLong("LAST_MESSAGE_ID"));
        conversation.setLastMessage(rs.getString("LAST_MESSAGE"));
        conversation.setLastMessageSenderId(rs.getLong("LAST_MESSAGE_SENDER_ID"));
        conversation.setLastMessageDatetime(
                rs.getObject("LAST_MESSAGE_DATETIME", LocalDateTime.class)
        );
        conversation.setUnreadMessageCount(rs.getInt("UNREAD_MESSAGE_COUNT"));

        return conversation;
    }
}