package com.shulv.common;

public final class AuthUser {

    private final long id;
    private final String username;

    public AuthUser(long id, String username) {
        this.id = id;
        this.username = username;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }
}
