package com.memoryassistant.dto;

public record AuthResponseDto(
        String accessToken,
        String tokenType
) {
}