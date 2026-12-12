package org.aston.core;

public class UserEvent {
    private String action;
    private Long userId;
    private String name;
    private String email;

    public UserEvent() {}

    public UserEvent(String action, Long userId, String name, String email) {
        this.action = action;
        this.userId = userId;
        this.name = name;
        this.email = email;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
