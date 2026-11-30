package com.preppilot.resource;

import com.preppilot.ai.RagService;
import com.preppilot.common.ExamType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {
    private final RagService rag;
    private final int maxCharacters;

    public ResourceController(RagService rag,
                              @Value("${app.ai.max-resource-characters:30000}") int maxCharacters) {
        this.rag = rag;
        this.maxCharacters = maxCharacters;
    }

    public record IngestRequest(@NotBlank String examType, @NotBlank @Size(max = 180) String title,
                                @NotBlank @Size(max = 30000) String content,
                                String source, String sourceDate) {}
    public record IngestResponse(String message, String examType, String title) {}

    @PostMapping("/ingest")
    public IngestResponse ingest(@Valid @RequestBody IngestRequest request) {
        if (request.content().length() > maxCharacters) {
            throw new IllegalArgumentException("Study material is too long. Maximum is " + maxCharacters + " characters.");
        }
        ExamType exam = ExamType.from(request.examType());
        rag.ingest(exam, request.title(), request.content(), request.source(), request.sourceDate());
        return new IngestResponse("Study material indexed for RAG retrieval.", exam.name(), request.title());
    }
}
