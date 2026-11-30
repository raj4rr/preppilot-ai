package com.preppilot.evaluation;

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
@RequestMapping("/api/evaluations")
public class EvaluationController {
    private final AiContentService ai;
    private final RagService rag;

    public EvaluationController(AiContentService ai, RagService rag) {
        this.ai = ai;
        this.rag = rag;
    }

    public record EvaluationRequest(@NotBlank String examType, @NotBlank String taskType,
                                    @NotBlank @Size(max = 12000) String prompt,
                                    @NotBlank @Size(max = 20000) String answer) {}
    public record EvaluationResponse(String examType, String assessmentType, String evaluation,
                                     String scoringNote, String generationSource) {}

    @PostMapping
    public EvaluationResponse evaluate(@Valid @RequestBody EvaluationRequest request) {
        ExamType exam = ExamType.from(request.examType());
        List<Document> documents = rag.search(request.prompt() + " " + request.taskType(), exam, 4);
        String context = documents.stream().map(Document::getText).collect(Collectors.joining("\n---\n"));
        String system;
        String disclaimer;
        if (exam == ExamType.IELTS) {
            system = "You are an IELTS practice assessor. Give constructive feedback under Task Achievement/Response, " +
                    "Coherence and Cohesion, Lexical Resource, and Grammatical Range and Accuracy. " +
                    "For speaking tasks, also address Fluency and Pronunciation based only on evidence actually supplied. " +
                    "Give an estimated band range only when the submitted response provides enough evidence. Explain uncertainty. " +
                    "Never claim to issue an official IELTS score. Finish with three actionable improvements and a short rewrite example.";
            disclaimer = "Practice feedback only. Any band estimate is indicative and is not an official IELTS result.";
        } else {
            system = "You are a UPSC mains answer writing mentor. Evaluate relevance to the question, conceptual accuracy, " +
                    "structure, depth, balance, examples, constitutional or policy grounding where relevant, and conclusion. " +
                    "Give a qualitative score out of 10 as a coaching estimate, identify missing dimensions, and show an improved outline. " +
                    "Do not invent facts, reports, case laws, committee names, statistics or citations.";
            disclaimer = "Coaching estimate only. It is not an official UPSC evaluation or prediction.";
        }
        String user = "Exam: " + exam + "\nTask type: " + request.taskType() + "\nQuestion / task:\n" + request.prompt()
                + "\n\nStudent response:\n" + request.answer()
                + (context.isBlank() ? "" : "\n\nRelevant user-provided reference material (use only when relevant):\n" + context);
        var generated = ai.generate(system, user);
        String evaluation = generated.orElse("The local Ollama model is not available yet. Start Ollama and pull the configured chat model, then submit this answer again. Your answer has not been scored.");
        return new EvaluationResponse(exam.name(), request.taskType(), evaluation, disclaimer,
                generated.isPresent() ? "OLLAMA" : "AI_UNAVAILABLE");
    }
}
