package com.flashlearn.dto;

import com.flashlearn.entity.Language;

public class AuthResponse {

    private String token;
    private Long userId;
    private String username;
    private Language selectedLanguage;

    public AuthResponse() {
    }

    public AuthResponse(String token, Long userId, String username, Language selectedLanguage) {
        this.token = token;
        this.userId = userId;
        this.username = username;
        this.selectedLanguage = selectedLanguage;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Language getSelectedLanguage() {
        return selectedLanguage;
    }

    public void setSelectedLanguage(Language selectedLanguage) {
        this.selectedLanguage = selectedLanguage;
    }
}
