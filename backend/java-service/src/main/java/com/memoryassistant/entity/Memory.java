package com.memoryassistant.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "memories")
public class Memory {

    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    private Instant createdAt;
    private Instant  updatedAt;

    // Required by JPA
    protected Memory() {
    }

    // Used by application code
    public Memory(String title, String content) {
        this.title = title;
        this.content = content;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }




}
