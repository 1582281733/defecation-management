package com.shulv.auth;

public class AuthResponse {

    public String token;
    public String username;

    public static AuthResponse of(String token, String username) {
        AuthResponse response = new AuthResponse();
        response.token = token;
        response.username = username;
        return response;
    }
}
