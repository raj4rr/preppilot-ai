package com.preppilot.common;

import com.preppilot.exam.MockTestService;
import com.preppilot.tutorial.TutorialService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final TutorialService tutorials;
    private final MockTestService tests;

    public DashboardController(TutorialService tutorials, MockTestService tests) {
        this.tutorials = tutorials;
        this.tests = tests;
    }

    @GetMapping
    public Map<String, Object> dashboard(@RequestParam String examType) {
        ExamType exam = ExamType.from(examType);
        return Map.of(
                "examType", exam.name(),
                "tutorials", tutorials.count(exam.name()),
                "mockTests", tests.countTests(exam.name()),
                "attempts", tests.countAttempts(exam.name())
        );
    }
}
