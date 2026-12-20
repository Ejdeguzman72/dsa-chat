package com.dsa.chat.domain;

public class UriConstants {

    public static final String USER_AUTHENTICATE_URI = "/auth/authenticate";
    public static final String USER_REGISTER_URI = "/auth/register";
    public static final String FORGOT_PASSWORD = "/auth/forgot-password";
    public static final String RESET_PASSWORD = "/auth/reset-password";
    public static final String AUTHORIZED_REQUESTS_PATH = "/auth/**";

    public static final String GET_ALL_USERS = "/users/all";
    public static final String GET_USER_BY_ID = "/users/search/id/{userId}";
    public static final String GET_USER_BY_USERNAME = "/users/search/username/{username}";
    public static final String UPDATE_DSA_USER_INFO = "/users/update";
    public static final String DELETE_USER_BY_ID = "/users/delete/{userId}";

    public static final String GET_ALL_MESSAGES ="/chat/all";
    public static final String GET_ALL_MESSAGE_DTO_ENTRIES = "/chat/all/dto";
    public static final String GET_MESSAGES_BY_USER="/chat/all/user/{userId}";
    public static final String GET_MESSAGE_BY_ID="/chat/search/chatMessageId/{chatMessageId}";
    public static final String SAVE_MESSAGE_INFO="/chat/save-message";
    public static final String UPDATE_MESSAGE_INFO="/chat/update-message";
    public static final String DELETE_MESSAGE="/chat/delete-message/{chatMessageId}";

    public static final String GET_ALL_EVENTS = "/events/all";
    public static final String GET_PAST_EVENTS = "/events/all/past-events";
    public static final String GET_UPCOMING_EVENTS = "/events/all/upcoming-events";
    public static final String GET_ALL_EVENTS_BY_TYPE = "/events/all/type/{eventType}";
    public static final String GET_EVENT_BY_ID = "/events/search/id/{eventId}";
    public static final String GET_EVENT_BY_NAME = "/events/search/name/{eventName}";
    public static final String ADD_EVENT_INFO = "/events/add";
    public static final String UPDATE_EVENT_INFO = "/events/update";
    public static final String DELETE_EVENT_INFO = "/events/delete/{eventId}";

    public static final String RETRIEVE_ATTENDEES_BY_EVENT = "/event-attendees/search/event/{eventId}";
    public static final String SAVE_ATTENDANCE = "/event-attendees/save-attendance";
    public static final String UPDATE_ATTENDANCE = "/event-attendees/update-attendance";

    public static final String GET_ALL_ANNOUNCEMENTS = "/announcements/all";
    public static final String GET_ANNOUNCEMENT = "/announcements/search/id/{announcementId}";
    public static final String CREATE_ANNOUNCEMENT = "/announcements/create-announcement";
    public static final String UPDATE_ANNOUNCEMENT = "/announcements/update-announcement";
    public static final String DELETE_ANNOUNCEMENT = "/announcements/delete/id/{announcementId}";

    // Direct Messages
    public static final String DIRECT_MESSAGE_BASE_PATH = "/direct-messages";
    public static final String SEND_DIRECT_MESSAGE = DIRECT_MESSAGE_BASE_PATH + "/send";
    public static final String GET_DIRECT_MESSAGE_CONVERSATION = DIRECT_MESSAGE_BASE_PATH + "/conversation/{otherUserId}";
    public static final String GET_UNREAD_DIRECT_MESSAGES = DIRECT_MESSAGE_BASE_PATH + "/unread";
    public static final String GET_UNREAD_DIRECT_MESSAGE_COUNT = DIRECT_MESSAGE_BASE_PATH + "/unread/count";
    public static final String MARK_DIRECT_MESSAGE_AS_READ = DIRECT_MESSAGE_BASE_PATH + "/{directMessageId}/read";
    public static final String MARK_DIRECT_MESSAGE_CONVERSATION_AS_READ = DIRECT_MESSAGE_BASE_PATH + "/conversation/{otherUserId}/read";
    public static final String DELETE_DIRECT_MESSAGE = DIRECT_MESSAGE_BASE_PATH + "/{directMessageId}";
    public static final String GET_DIRECT_MESSAGE_CONVERSATIONS = DIRECT_MESSAGE_BASE_PATH + "/conversations";
}