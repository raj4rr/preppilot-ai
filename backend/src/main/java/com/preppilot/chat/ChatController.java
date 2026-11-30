package com.preppilot.chat;

import com.preppilot.ai.AiContentService;
import com.preppilot.ai.RagService;
import com.preppilot.common.ExamType;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final AiContentService ai;
    private final RagService rag;

    public ChatController(AiContentService ai, RagService rag) {
        this.ai = ai;
        this.rag = rag;
    }

    public record ChatRequest(@NotBlank String examType, @NotBlank @Size(max = 5000) String message) {}
    public record ChatResponse(String examType, String reply, int referencesUsed, String generationSource) {}

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        ExamType exam = ExamType.from(request.examType());
        List<Document> references = rag.search(request.message(), exam, 5);
        String context = references.stream().map(doc -> "[" + doc.getMetadata().getOrDefault("title", "Study material")
                + "]\n" + doc.getText()).collect(Collectors.joining("\n\n---\n\n"));
        String system = "You are PrepPilot, a supportive tutor for " + exam + ". " +
                "Explain concepts clearly, use examples, ask a brief follow-up question when helpful, and state uncertainty. " +
                "For UPSC current affairs, do not invent recent facts, dates or sources. For IELTS, give practical language examples. " +
                "Use the supplied reference context when relevant, mention the reference title(s) you relied on, and say when it does not contain the answer.";
        String user = request.message() + (context.isBlank() ? "" : "\n\nRetrieved study material:\n" + context);
        var generated = ai.generate(system, user);
        return new ChatResponse(exam.name(), generated.orElse(
                "Your local Ollama model is not responding. Start Ollama, pull the configured model, and try again. " +
                "You can still generate sample tests and use built-in starter lessons while AI is offline."),
                references.size(), generated.isPresent() ? "OLLAMA" : "AI_UNAVAILABLE");
    }
}
