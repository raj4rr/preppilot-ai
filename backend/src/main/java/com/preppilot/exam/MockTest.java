package com.preppilot.exam;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mock_tests")
public class MockTest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String examType;
    private String title;
    private String topic;
    private String difficulty;
    private Integer durationMinutes;
    private String generationSource;
    private Instant createdAt;

    @OneToMany(mappedBy = "test", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private List<Question> questions = new ArrayList<>();

    protected MockTest() {}

    public MockTest(String examType, String title, String topic, String difficulty,
                    Integer durationMinutes, String generationSource) {
        this.examType = examType;
        this.title = title;
        this.topic = topic;
        this.difficulty = difficulty;
        this.durationMinutes = durationMinutes;
        this.generationSource = generationSource;
        this.createdAt = Instant.now();
    }

    public void addQuestion(Question question) {
        question.setTest(this);
        this.questions.add(question);
    }

    public Long getId() { return id; }
    public String getExamType() { return examType; }
    public String getTitle() { return title; }
    public String getTopic() { return topic; }
    public String getDifficulty() { return difficulty; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public String getGenerationSource() { return generationSource; }
    public Instant getCreatedAt() { return createdAt; }
    public List<Question> getQuestions() { return questions; }
}
