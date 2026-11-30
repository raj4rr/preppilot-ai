package com.preppilot.exam;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class ExamDtos {
    private ExamDtos() {}

    public record GenerateTestRequest(
            @NotBlank String examType,
            @NotBlank @Size(max = 180) String topic,
            @NotBlank String difficulty,
            @NotNull @Min(1) @Max(20) Integer numberOfQuestions,
            @NotNull @Min(5) @Max(240) Integer durationMinutes
    ) {}

    public record QuestionView(Long id, String prompt, String optionA, String optionB,
                               String optionC, String optionD) {
        static QuestionView from(Question q) {
            return new QuestionView(q.getId(), q.getPrompt(), q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD());
        }
    }

    public record TestSummary(Long id, String examType, String title, String topic, String difficulty,
                              Integer durationMinutes, Integer questionCount, String generationSource, Instant createdAt) {
        static TestSummary from(MockTest test) {
            return new TestSummary(test.getId(), test.getExamType(), test.getTitle(), test.getTopic(),
                    test.getDifficulty(), test.getDurationMinutes(), test.getQuestions().size(),
                    test.getGenerationSource(), test.getCreatedAt());
        }
    }

    public record TestDetails(Long id, String examType, String title, String topic, String difficulty,
                              Integer durationMinutes, String generationSource, List<QuestionView> questions) {
        static TestDetails from(MockTest test) {
            return new TestDetails(test.getId(), test.getExamType(), test.getTitle(), test.getTopic(),
                    test.getDifficulty(), test.getDurationMinutes(), test.getGenerationSource(),
                    test.getQuestions().stream().map(QuestionView::from).toList());
        }
    }

    public record SubmitRequest(String candidateName, @NotNull Map<Long, String> answers) {}

    public record AnswerReview(Long questionId, String prompt, String selectedOption,
                               String correctOption, boolean correct, String explanation) {}

    public record TestResult(Long attemptId, Long testId, String examType, int score,
                             int totalQuestions, int percentage, String performanceMessage,
                             List<AnswerReview> review, Instant submittedAt) {}
}
