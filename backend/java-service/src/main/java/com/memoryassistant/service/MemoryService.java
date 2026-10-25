package com.memoryassistant.service;

import com.memoryassistant.entity.Memory;
import com.memoryassistant.repository.MemoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class MemoryService {

    private final MemoryRepository memoryRepository;

    public MemoryService(MemoryRepository memoryRepository) {
        this.memoryRepository = memoryRepository;
    }

    @Transactional
    public Memory createMemory(String title, String content) {

        if (!StringUtils.hasText(title)) {
            throw new IllegalArgumentException("Memory title must not be blank");
        }

        if (!StringUtils.hasText(content)) {
            throw new IllegalArgumentException("Memory content must not be blank");
        }

        Memory memory = new Memory(title, content);
        return memoryRepository.save(memory);

    }

}
