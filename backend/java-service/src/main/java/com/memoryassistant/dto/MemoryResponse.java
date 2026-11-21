package com.memoryassistant.dto;

import java.time.Instant;

public record MemoryResponse(

       Long id,
       String title,
       String content,
       Instant createdAt,
       Instant  updatedAt

) {
}
