package com.memoryassistant.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "demo_entities")
public class DemoEntity {

    @Id
    @GeneratedValue
    private Long id;
    private String name;

    // No args constructor
    public DemoEntity() {
    }

    // Getter
    public DemoEntity(String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
