package com.swiftdispatch.auth.dto;

public class ApiErrorResponse {
    private boolean success = false;
    private String error;
    private int attemptsRemaining;

    public ApiErrorResponse() {}

    public ApiErrorResponse(String error) {
        this.success = false;
        this.error = error;
    }

    public ApiErrorResponse(String error, int attemptsRemaining) {
        this.success = false;
        this.error = error;
        this.attemptsRemaining = attemptsRemaining;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public int getAttemptsRemaining() { return attemptsRemaining; }
    public void setAttemptsRemaining(int attemptsRemaining) { this.attemptsRemaining = attemptsRemaining; }
}
