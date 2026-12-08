package com.campus.radarapp.data.model;

public class AuthResponse {
    public String accessToken;
    public String tokenType;
    public long expiresInSeconds;
    public UserResponse user;
}
