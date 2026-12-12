package com.memoryassistant.repository;

import com.memoryassistant.entity.Memory;
import com.memoryassistant.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MemoryRepository extends JpaRepository<Memory,Long> {

    Optional<Memory> findByIdAndUser(Long id, User user);
    List<Memory> findAllByUser(User user);

}
