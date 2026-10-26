package com.example.task_management.dto;
import com.example.task_management.dto.AuthResponse;
public class AuthResponse {

    private String accessToken;

    private String tokenType;

    public AuthResponse(String accessToken, String tokenType) {
        this.accessToken = accessToken;
        this.tokenType = tokenType;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }
}