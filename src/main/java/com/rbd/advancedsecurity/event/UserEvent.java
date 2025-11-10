package com.rbd.advancedsecurity.event;

import com.rbd.advancedsecurity.entities.UserEntity;
import com.rbd.advancedsecurity.enumeration.EventType;
import java.util.Map;

public class UserEvent {
    private final EventType event;
    private final UserEntity user;
    private final Map<String, Object> data;

    public UserEvent(EventType event, UserEntity user, Map<String, Object> data) {
        this.event = event;
        this.user = user;
        this.data = data;
    }

    public EventType getEvent() {
        return event;
    }

    public UserEntity getUser() {
        return user;
    }

    public Map<String, Object> getData() {
        return data;
    }
}