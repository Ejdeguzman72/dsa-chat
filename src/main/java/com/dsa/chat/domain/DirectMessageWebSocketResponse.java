package com.dsa.chat.domain;

import java.time.LocalDateTime;

public class DirectMessageWebSocketResponse {

    private WebSocketMessageType type;
    private long directMessageId;
    private long senderId;
    private String senderUsername;
    private long receiverId;
    private String content;
    private LocalDateTime sentDatetime;
    private LocalDateTime readDatetime;

    public WebSocketMessageType getType() {
        return type;
    }

    public void setType(WebSocketMessageType type) {
        this.type = type;
    }

    public long getDirectMessageId() {
        return directMessageId;
    }

    public void setDirectMessageId(long directMessageId) {
        this.directMessageId = directMessageId;
    }

    public long getSenderId() {
        return senderId;
    }

    public void setSenderId(long senderId) {
        this.senderId = senderId;
    }

    public String getSenderUsername() {
        return senderUsername;
    }

    public void setSenderUsername(String senderUsername) {
        this.senderUsername = senderUsername;
    }

    public long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(long receiverId) {
        this.receiverId = receiverId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getSentDatetime() {
        return sentDatetime;
    }

    public void setSentDatetime(LocalDateTime sentDatetime) {
        this.sentDatetime = sentDatetime;
    }

    public LocalDateTime getReadDatetime() {
        return readDatetime;
    }

    public void setReadDatetime(LocalDateTime readDatetime) {
        this.readDatetime = readDatetime;
    }
}