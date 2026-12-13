
package com.productinventory.enums;

public enum ErrorCode {

    INVALID_INPUT("PR40001", "Invalid input"),
    AUTHENTICATION_ERROR("PR40101", "Authentication error"),
    NOT_AUTHORIZED("PR40301", "Not authorized"),
    RESOURCE_NOT_FOUND("PR40401", "Resource not found"),
    SERVER_ERROR("PR50001", "Internal server error");

    private final String code;
    private final String message;

    ErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
