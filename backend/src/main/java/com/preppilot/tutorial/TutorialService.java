package com.preppilot.tutorial;

import com.preppilot.ai.AiContentService;
import com.preppilot.common.ExamType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TutorialService {
    private final TutorialRepository repository;
    private final AiContentService ai;

    public TutorialService(TutorialRepository repository, AiContentService ai) {
        this.repository = repository;
        this.ai = ai;
    }

    @Transactional
    public TutorialDtos.TutorialResponse generate(TutorialDtos.GenerateRequest request) {
        ExamType exam = ExamType.from(request.examType());
        String language = request.language() == null || request.language().isBlank() ? "English" : request.language().trim();
        String system = "You are PrepPilot, an expert examination educator. Create accurate, structured learning material. " +
                "Use clear headings, examples, a short recap, and 3 self-check questions with answers. " +
                "For IELTS, align to the official four skills and explain that advice is for practice, not an official score. " +
                "For UPSC, distinguish stable syllabus concepts from current affairs and never invent citations or dates. " +
                "Return useful Markdown, not JSON.";
        String prompt = "Exam: " + exam + "\nTopic: " + request.topic() + "\nLevel: " + request.level() +
                "\nLanguage: " + language + "\nCreate a focused tutorial suitable for self-study.";

        Optional<String> generated = ai.generate(system, prompt);
        String content = generated.orElseGet(() -> fallbackTutorial(exam, request.topic(), request.level(), language));
        String title = exam + " • " + request.topic();
        Tutorial saved = repository.save(new Tutorial(exam.name(), title, request.topic(), request.level(),
                language, content, generated.isPresent() ? "OLLAMA" : "BUILT_IN_FALLBACK"));
        return TutorialDtos.TutorialResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<TutorialDtos.TutorialResponse> list(String examType) {
        ExamType exam = ExamType.from(examType);
        return repository.findTop20ByExamTypeOrderByCreatedAtDesc(exam.name()).stream()
                .map(TutorialDtos.TutorialResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TutorialDtos.TutorialResponse get(Long id) {
        return repository.findById(id).map(TutorialDtos.TutorialResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("Tutorial not found: " + id));
    }

    public long count(String examType) {
        return repository.countByExamType(examType);
    }

    private String fallbackTutorial(ExamType exam, String topic, String level, String language) {
        if (exam == ExamType.IELTS) {
            return "# " + topic + " — IELTS tutorial\n\n" +
                    "**Level:** " + level + "  \n**Language:** " + language + "\n\n" +
                    "## Learning objectives\n- Understand the task requirements and assessment criteria.\n" +
                    "- Build a repeatable practice method.\n- Review mistakes and improve accuracy.\n\n" +
                    "## Step-by-step method\n1. Read the task carefully and identify its purpose.\n" +
                    "2. Note the key words, constraints and the expected response.\n" +
                    "3. Plan your answer before responding.\n" +
                    "4. Check clarity, grammar, vocabulary and task completion.\n\n" +
                    "## Practice activity\nComplete one short practice task on **" + topic + "**. Record the time taken and list three improvements.\n\n" +
                    "## Self-check\n1. Did you address every part of the task?\n2. Is your response logically organised?\n3. Which two errors will you correct in your next attempt?\n\n" +
                    "*Starter lesson generated locally by PrepPilot. Connect Ollama to generate a topic-specific expanded lesson.*";
        }
        return "# " + topic + " — UPSC tutorial\n\n**Level:** " + level + "  \n**Language:** " + language + "\n\n" +
                "## Syllabus connection\nIdentify the relevant GS paper, syllabus line and recurring themes before studying this topic.\n\n" +
                "## Study framework\n1. Define the core concepts and important terms.\n2. Understand historical, constitutional, economic, social or environmental context as relevant.\n" +
                "3. Examine causes, impacts, challenges and possible solutions.\n4. Prepare concise notes with examples and balanced arguments.\n" +
                "5. Practise one prelims MCQ and one mains-style answer.\n\n" +
                "## Mains answer structure\n- Introduction: define the issue and establish context.\n- Body: organise arguments under clear subheadings.\n- Way forward: give practical, constitutional and inclusive measures.\n- Conclusion: close with a balanced, forward-looking statement.\n\n" +
                "## Self-check\n1. Can you explain the key concept without notes?\n2. Can you connect it to the syllabus?\n3. Can you support your answer with verified examples?\n\n" +
                "*Starter lesson generated locally by PrepPilot. Add verified source material and connect Ollama for a detailed topic-specific lesson.*";
    }
}
