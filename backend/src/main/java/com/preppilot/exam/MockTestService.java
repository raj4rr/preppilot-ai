package com.preppilot.exam;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import com.preppilot.ai.AiContentService;
import com.preppilot.common.ExamType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class MockTestService {
    private final MockTestRepository testRepository;
    private final AttemptRepository attemptRepository;
    private final AiContentService ai;
    private final JsonMapper objectMapper;

    public MockTestService(MockTestRepository testRepository, AttemptRepository attemptRepository,
                           AiContentService ai, JsonMapper objectMapper) {
        this.testRepository = testRepository;
        this.attemptRepository = attemptRepository;
        this.ai = ai;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ExamDtos.TestSummary generate(ExamDtos.GenerateTestRequest request) {
        ExamType exam = ExamType.from(request.examType());
        int count = Math.min(20, Math.max(1, request.numberOfQuestions()));
        String system = "You are an expert exam question writer. Generate original, clear and unambiguous multiple-choice questions. " +
                "Return ONLY one valid JSON object with a top-level questions array. Each item must have exactly: " +
                "question, optionA, optionB, optionC, optionD, correctOption (A/B/C/D), explanation. " +
                "Every question must have exactly one correct answer. Avoid fabricated current-affairs facts. " +
                "For IELTS, test practical English usage, vocabulary, grammar, reading or listening concepts; do not claim official IELTS questions. " +
                "For UPSC, keep questions aligned to the syllabus and explain the reasoning.";
        String prompt = "Exam: " + exam + "\nTopic: " + request.topic() + "\nDifficulty: " + request.difficulty() +
                "\nNumber of questions: " + count + "\nCreate original practice questions.";

        var generated = ai.generate(system, prompt);
        List<Question> questions = generated.map(this::parseQuestions).orElseGet(ArrayList::new);
        boolean completeAiSet = generated.isPresent() && questions.size() >= count;
        if (questions.size() < count) {
            List<Question> fallback = fallbackQuestions(exam);
            for (int i = 0; questions.size() < count; i++) {
                Question q = fallback.get(i % fallback.size());
                questions.add(new Question(
                        q.getPrompt(), q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD(),
                        q.getCorrectOption(), q.getExplanation()));
            }
        }
        if (questions.size() > count) questions = new ArrayList<>(questions.subList(0, count));

        MockTest test = new MockTest(exam.name(), exam + " practice: " + request.topic(), request.topic(),
                request.difficulty(), request.durationMinutes(), completeAiSet ? "OLLAMA" : "BUILT_IN_FALLBACK");
        questions.forEach(test::addQuestion);
        return ExamDtos.TestSummary.from(testRepository.save(test));
    }

    @Transactional(readOnly = true)
    public List<ExamDtos.TestSummary> list(String examType) {
        ExamType exam = ExamType.from(examType);
        return testRepository.findTop30ByExamTypeOrderByCreatedAtDesc(exam.name()).stream()
                .map(ExamDtos.TestSummary::from).toList();
    }

    @Transactional(readOnly = true)
    public ExamDtos.TestDetails get(Long id) {
        MockTest test = testRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mock test not found: " + id));
        return ExamDtos.TestDetails.from(test);
    }

    @Transactional
    public ExamDtos.TestResult submit(Long id, ExamDtos.SubmitRequest request) {
        MockTest test = testRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Mock test not found: " + id));
        int score = 0;
        List<ExamDtos.AnswerReview> review = new ArrayList<>();
        for (Question question : test.getQuestions()) {
            String selected = request.answers().get(question.getId());
            selected = selected == null ? "" : selected.trim().toUpperCase(Locale.ROOT);
            boolean correct = question.getCorrectOption().equalsIgnoreCase(selected);
            if (correct) score++;
            review.add(new ExamDtos.AnswerReview(question.getId(), question.getPrompt(), selected,
                    question.getCorrectOption(), correct, question.getExplanation()));
        }
        int total = test.getQuestions().size();
        int percentage = total == 0 ? 0 : Math.round(score * 100.0f / total);
        String answersJson;
        try { answersJson = objectMapper.writeValueAsString(request.answers()); }
        catch (Exception ex) { answersJson = "{}"; }
        String name = request.candidateName() == null || request.candidateName().isBlank()
                ? "Student" : request.candidateName().trim();
        Attempt attempt = attemptRepository.save(new Attempt(test, name, score, total, percentage, answersJson));
        String message = percentage >= 85 ? "Excellent work — keep practising to maintain consistency."
                : percentage >= 60 ? "Good progress — review the explanations for missed questions."
                : "Keep going — revisit the topic lesson and try another practice test.";
        return new ExamDtos.TestResult(attempt.getId(), test.getId(), test.getExamType(), score,
                total, percentage, message, review, attempt.getSubmittedAt());
    }

    public long countTests(String examType) { return testRepository.countByExamType(examType); }
    public long countAttempts(String examType) { return attemptRepository.countByTest_ExamType(examType); }

    private List<Question> parseQuestions(String raw) {
        try {
            int start = raw.indexOf('{');
            int end = raw.lastIndexOf('}');
            if (start < 0 || end <= start) return List.of();
            JsonNode root = objectMapper.readTree(raw.substring(start, end + 1));
            JsonNode array = root.path("questions");
            if (!array.isArray()) return List.of();
            List<Question> parsed = new ArrayList<>();
            for (JsonNode item : array) {
                String question = value(item, "question");
                String a = value(item, "optionA");
                String b = value(item, "optionB");
                String c = value(item, "optionC");
                String d = value(item, "optionD");
                String answer = value(item, "correctOption").toUpperCase(Locale.ROOT);
                String explanation = value(item, "explanation");
                if (question.isBlank() || a.isBlank() || b.isBlank() || c.isBlank() || d.isBlank()
                        || !List.of("A", "B", "C", "D").contains(answer)) continue;
                parsed.add(new Question(question, a, b, c, d, answer,
                        explanation.isBlank() ? "Review the concept and compare each option." : explanation));
            }
            return parsed;
        } catch (Exception ignored) {
            return List.of();
        }
    }

    private String value(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isMissingNode() || value.isNull() ? "" : value.asText("").trim();
    }

    private List<Question> fallbackQuestions(ExamType exam) {
        if (exam == ExamType.IELTS) {
            return List.of(
                    new Question("Choose the grammatically correct sentence.", "She has lived here for five years.", "She live here since five years.", "She is live here for five years.", "She has live here five years.", "A", "Present perfect is used for a situation that began in the past and continues now; use 'for' with a duration."),
                    new Question("Which phrase is most appropriate in a formal academic essay?", "A lot of people think", "It is widely argued that", "Kids these days say", "You know that", "B", "Formal academic writing uses precise and appropriately formal expressions."),
                    new Question("Select the correct linking word: The evidence was limited; ___, the conclusion was cautious.", "therefore", "although", "unless", "meanwhile", "A", "'Therefore' introduces a logical result."),
                    new Question("What should a candidate do first in IELTS Writing Task 2?", "Copy the question", "Plan a clear position and paragraph structure", "Write the conclusion only", "Use as many idioms as possible", "B", "A brief plan helps answer the prompt coherently and maintain a clear argument."),
                    new Question("Which skill is assessed when identifying a speaker's attitude in a recording?", "Listening", "Handwriting", "Spelling only", "Typing speed", "A", "Recognising attitude, opinion and purpose is a listening comprehension skill."),
                    new Question("Choose the best synonym for 'significant'.", "Minor", "Important", "Unclear", "Temporary", "B", "'Important' is a close synonym for 'significant' in this context."),
                    new Question("Which sentence uses a correct conditional form?", "If I will study, I pass.", "If I studied, I will pass yesterday.", "If I study, I will improve.", "If I study, I would improved.", "C", "The first conditional uses present simple in the if-clause and will plus base verb in the main clause."),
                    new Question("In IELTS Reading, what is skimming mainly used for?", "Finding the general idea quickly", "Translating every word", "Checking pronunciation", "Memorising the passage", "A", "Skimming is rapid reading to understand the overall message or structure."),
                    new Question("Which feature most improves coherence in an essay?", "Unrelated examples", "Clear progression of ideas", "Long sentences only", "Repeated vocabulary", "B", "Logical sequencing and clear links between ideas improve coherence."),
                    new Question("Which word is an adjective?", "Quickly", "Improve", "Careful", "Agreement", "C", "'Careful' describes a noun and is an adjective."),
                    new Question("Choose the correct preposition: She is interested ___ learning languages.", "on", "at", "in", "for", "C", "The adjective 'interested' is commonly followed by the preposition 'in'.")
            );
        }
        return List.of(
                new Question("Which part of the Constitution of India contains the Fundamental Rights?", "Part II", "Part III", "Part IV", "Part IVA", "B", "Fundamental Rights are contained in Part III, Articles 12–35."),
                new Question("The Directive Principles of State Policy are contained in which part?", "Part I", "Part III", "Part IV", "Part V", "C", "DPSPs are contained in Part IV, Articles 36–51."),
                new Question("Which body conducts the Civil Services Examination in India?", "Election Commission of India", "Union Public Service Commission", "Staff Selection Commission", "Finance Commission", "B", "The UPSC conducts the Civil Services Examination for services under the Union."),
                new Question("The term 'secular' was added to the Preamble by which amendment?", "24th Amendment", "42nd Amendment", "44th Amendment", "73rd Amendment", "B", "The 42nd Constitutional Amendment Act, 1976 added 'Socialist' and 'Secular' to the Preamble."),
                new Question("Which of the following is a non-renewable energy source?", "Solar", "Wind", "Coal", "Tidal", "C", "Coal is a fossil fuel and is non-renewable on a human timescale."),
                new Question("Which institution audits the accounts of the Union and State governments?", "Finance Commission", "Comptroller and Auditor General of India", "NITI Aayog", "Attorney General of India", "B", "The CAG audits receipts and expenditure of the Union and States under the Constitution."),
                new Question("A Money Bill is defined under which Article of the Constitution?", "Article 108", "Article 110", "Article 112", "Article 123", "B", "Article 110 defines a Money Bill and its scope."),
                new Question("Which schedule of the Constitution deals with allocation of seats in the Rajya Sabha?", "Second Schedule", "Fourth Schedule", "Seventh Schedule", "Tenth Schedule", "B", "The Fourth Schedule deals with allocation of seats in the Council of States."),
                new Question("The basic structure doctrine is associated with which Supreme Court case?", "Golaknath v. State of Punjab", "Kesavananda Bharati v. State of Kerala", "Maneka Gandhi v. Union of India", "Minerva Mills v. Union of India", "B", "The 1973 Kesavananda Bharati judgment established the basic structure limitation on Parliament's amending power."),
                new Question("Which constitutional body recommends the distribution of tax revenues between the Union and States?", "Finance Commission", "Election Commission", "UPSC", "GST Council Secretariat", "A", "The Finance Commission is constituted under Article 280 and recommends tax devolution and related matters.")
        );
    }
}
