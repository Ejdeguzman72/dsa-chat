package com.dsa.chat.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.time.LocalDateTime;
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@CrossOrigin
public class DirectMessageConversation {

    private long userId;
    private String username;
    private long lastMessageId;
    private String lastMessage;
    private long lastMessageSenderId;
    private LocalDateTime lastMessageDatetime;
    private int unreadMessageCount;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public long getLastMessageId() {
        return lastMessageId;
    }

    public void setLastMessageId(long lastMessageId) {
        this.lastMessageId = lastMessageId;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public long getLastMessageSenderId() {
        return lastMessageSenderId;
    }

    public void setLastMessageSenderId(long lastMessageSenderId) {
        this.lastMessageSenderId = lastMessageSenderId;
    }

    public LocalDateTime getLastMessageDatetime() {
        return lastMessageDatetime;
    }

    public void setLastMessageDatetime(LocalDateTime lastMessageDatetime) {
        this.lastMessageDatetime = lastMessageDatetime;
    }

    public int getUnreadMessageCount() {
        return unreadMessageCount;
    }

    public void setUnreadMessageCount(int unreadMessageCount) {
        this.unreadMessageCount = unreadMessageCount;
    }
}