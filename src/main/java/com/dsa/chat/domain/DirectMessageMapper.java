package com.dsa.chat.domain;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

@Component
public class DirectMessageMapper implements RowMapper<DirectMessage> {
    @Override
    public DirectMessage mapRow(ResultSet rs, int rowNum) throws SQLException {
        DirectMessage dm = new DirectMessage();
        dm.setDirectMessageId(rs.getLong("DIRECT_MESSAGE_ID"));
        dm.setSenderId(rs.getLong("SENDER_ID"));
        dm.setReceiverId(rs.getLong("RECEIVER_ID"));
        dm.setContent(rs.getString("CONTENT"));
        dm.setSentDatetime(rs.getObject("SENT_DATETIME", LocalDateTime.class));
        dm.setReadDatetime(rs.getObject("READ_DATETIME", LocalDateTime.class));
        dm.setCreateTime(rs.getObject("CREATE_TIME", LocalDateTime.class));

        return dm;
    }
}
