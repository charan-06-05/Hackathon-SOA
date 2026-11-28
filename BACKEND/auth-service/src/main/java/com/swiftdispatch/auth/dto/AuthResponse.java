package com.swiftdispatch.auth.dto;

public class AuthResponse {
    private boolean success;
    private String token;
    private String userId;
    private String role;
    private String fullName;
    private String email;
    private String avatarUrl;
    private String message;

    public AuthResponse() {}

    public AuthResponse(boolean success, String token, String userId, String role,
                        String fullName, String email, String avatarUrl, String message) {
        this.success = success;
        this.token = token;
        this.userId = userId;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
        this.avatarUrl = avatarUrl;
        this.message = message;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
