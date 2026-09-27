package com.memoryassistant.dto;

import jakarta.validation.constraints.NotBlank;

public record MessageRequest(
        @NotBlank
        String message
) {

}
