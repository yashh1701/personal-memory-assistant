package com.memoryassistant.controller;

import com.memoryassistant.dto.MemoryCreateRequest;
import com.memoryassistant.dto.MemoryResponse;
import com.memoryassistant.dto.MemoryUpdateRequest;
import com.memoryassistant.entity.Memory;
import com.memoryassistant.service.MemoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memories")
public class MemoryController {
    private final MemoryService memoryService;

    public MemoryController(MemoryService memoryService) {
        this.memoryService = memoryService;
    }

    @PostMapping
    public ResponseEntity<MemoryResponse> createMemory(
            @Valid @RequestBody MemoryCreateRequest request) {

        Memory savedMemory = memoryService.createMemory(
                request.title(),
                request.content()
        );

        MemoryResponse response = new MemoryResponse(
                savedMemory.getId(),
                savedMemory.getTitle(),
                savedMemory.getContent(),
                savedMemory.getCreatedAt(),
                savedMemory.getUpdatedAt()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MemoryResponse> getMemoryById(@PathVariable Long id) {

        Memory memory = memoryService.getMemoryById(id);

        MemoryResponse response = new MemoryResponse(
                memory.getId(),
                memory.getTitle(),
                memory.getContent(),
                memory.getCreatedAt(),
                memory.getUpdatedAt()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<MemoryResponse>> getAllMemories() {

        List<Memory> memories = memoryService.getAllMemories();

        List<MemoryResponse> response = memories.stream()
                .map(memory -> new MemoryResponse(
                        memory.getId(),
                        memory.getTitle(),
                        memory.getContent(),
                        memory.getCreatedAt(),
                        memory.getUpdatedAt()
                ))
                .toList();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MemoryResponse> updateMemory(@PathVariable Long id,@Valid @RequestBody MemoryUpdateRequest request) {

        Memory updatedMemory = memoryService.updateMemory(id,request.title(),request.content());

        MemoryResponse response = new MemoryResponse(
                updatedMemory.getId(),
                updatedMemory.getTitle(),
                updatedMemory.getContent(),
                updatedMemory.getCreatedAt(),
                updatedMemory.getUpdatedAt()
        );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMemory(@PathVariable Long id) {

        memoryService.deleteMemory(id);

        return ResponseEntity.noContent().build();
    }
}
