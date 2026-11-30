package com.preppilot.exam;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "test_attempts")
public class Attempt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_id", nullable = false)
    private MockTest test;

    private String candidateName;
    private Integer score;
    private Integer totalQuestions;
    private Integer percentage;
    @Column(columnDefinition = "text")
    private String answersJson;
    private Instant submittedAt;

    protected Attempt() {}

    public Attempt(MockTest test, String candidateName, Integer score, Integer totalQuestions,
                   Integer percentage, String answersJson) {
        this.test = test;
        this.candidateName = candidateName;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.percentage = percentage;
        this.answersJson = answersJson;
        this.submittedAt = Instant.now();
    }

    public Long getId() { return id; }
    public MockTest getTest() { return test; }
    public String getCandidateName() { return candidateName; }
    public Integer getScore() { return score; }
    public Integer getTotalQuestions() { return totalQuestions; }
    public Integer getPercentage() { return percentage; }
    public Instant getSubmittedAt() { return submittedAt; }
}
