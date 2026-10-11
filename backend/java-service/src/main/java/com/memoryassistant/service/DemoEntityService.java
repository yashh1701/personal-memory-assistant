package com.memoryassistant.service;


import com.memoryassistant.entity.DemoEntity;
import com.memoryassistant.repository.DemoEntityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DemoEntityService {

    private final DemoEntityRepository repository;

    public DemoEntityService(DemoEntityRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void updateName(Long id, String newName) {
        DemoEntity entity = repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Demo entity not found"));

        entity.setName(newName);
    }

}
