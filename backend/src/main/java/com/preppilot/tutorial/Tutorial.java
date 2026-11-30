package com.preppilot.tutorial;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "tutorials")
public class Tutorial {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String examType;
    private String title;
    private String topic;
    private String level;
    private String language;
    @Column(columnDefinition = "text")
    private String content;
    private String generationSource;
    private Instant createdAt;

    protected Tutorial() {}

    public Tutorial(String examType, String title, String topic, String level, String language,
                    String content, String generationSource) {
        this.examType = examType;
        this.title = title;
        this.topic = topic;
        this.level = level;
        this.language = language;
        this.content = content;
        this.generationSource = generationSource;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getExamType() { return examType; }
    public String getTitle() { return title; }
    public String getTopic() { return topic; }
    public String getLevel() { return level; }
    public String getLanguage() { return language; }
    public String getContent() { return content; }
    public String getGenerationSource() { return generationSource; }
    public Instant getCreatedAt() { return createdAt; }
}
