package com.memoryassistant.service;

import com.memoryassistant.entity.Memory;
import com.memoryassistant.entity.User;
import com.memoryassistant.exception.MemoryNotFoundException;
import com.memoryassistant.repository.MemoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MemoryService {

    private final MemoryRepository memoryRepository;
    private final CurrentUserService currentUserService;

    @Transactional
    public Memory createMemory(String title, String content) {

        if (!StringUtils.hasText(title)) {
            throw new IllegalArgumentException("Memory title must not be blank");
        }

        if (!StringUtils.hasText(content)) {
            throw new IllegalArgumentException("Memory content must not be blank");
        }

        User currentUser = currentUserService.getCurrentUser();

        Memory memory = new Memory(title, content);
        memory.setUser(currentUser);

        return memoryRepository.save(memory);

    }

    public Memory getMemoryById(Long id) {
        User currentUser = currentUserService.getCurrentUser();
        return memoryRepository.findByIdAndUser(id, currentUser).orElseThrow(() -> new MemoryNotFoundException(id));
    }

    public List<Memory> getAllMemories() {
        User currentUser = currentUserService.getCurrentUser();
        return memoryRepository.findAllByUser(currentUser);
    }

    @Transactional
    public Memory updateMemory(Long id, String title, String content) {

        User currentUser = currentUserService.getCurrentUser(); // retrieves the authenticated user's database entity.
        Memory memory = memoryRepository.findByIdAndUser(id, currentUser).orElseThrow(() -> new MemoryNotFoundException(id)); // searches for the requested memory belonging to that user.
        memory.setTitle(title);
        memory.setContent(content);
        return memory;
    }

    @Transactional
    public void deleteMemory(Long id) {

        User currentUser = currentUserService.getCurrentUser();
        Memory memory = memoryRepository.findByIdAndUser(id, currentUser).orElseThrow(() -> new MemoryNotFoundException(id));
        memoryRepository.delete(memory);
    }
}
