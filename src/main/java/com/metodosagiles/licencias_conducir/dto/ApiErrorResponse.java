package com.metodosagiles.licencias_conducir.dto;

public class ApiErrorResponse {
    private String errorCode;
    private String message;

    public ApiErrorResponse() {
    }

    public ApiErrorResponse(String errorCode, String message) {
        this.errorCode = errorCode;
        this.message = message;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
