package com.memoryassistant.dto;

public record ApiErrorResponse(
        int status,
        String message,
        String path
) {
}
