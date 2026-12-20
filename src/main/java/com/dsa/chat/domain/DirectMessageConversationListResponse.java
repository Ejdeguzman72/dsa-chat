package com.dsa.chat.domain;

import java.util.List;

public class DirectMessageConversationListResponse {

    private List<DirectMessageConversation> list;

    public List<DirectMessageConversation> getList() {
        return list;
    }

    public void setList(List<DirectMessageConversation> list) {
        this.list = list;
    }
}