package com.preppilot.tutorial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class TutorialDtos {
    private TutorialDtos() {}

    public record GenerateRequest(
            @NotBlank String examType,
            @NotBlank @Size(max = 180) String topic,
            @NotBlank String level,
            String language
    ) {}

    public record TutorialResponse(
            Long id, String examType, String title, String topic, String level,
            String language, String content, String generationSource, Instant createdAt
    ) {
        public static TutorialResponse from(Tutorial tutorial) {
            return new TutorialResponse(tutorial.getId(), tutorial.getExamType(), tutorial.getTitle(),
                    tutorial.getTopic(), tutorial.getLevel(), tutorial.getLanguage(), tutorial.getContent(),
                    tutorial.getGenerationSource(), tutorial.getCreatedAt());
        }
    }
}
