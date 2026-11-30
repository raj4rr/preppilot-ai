package com.preppilot.exam;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tests")
public class MockTestController {
    private final MockTestService service;

    public MockTestController(MockTestService service) { this.service = service; }

    @PostMapping("/generate")
    public ExamDtos.TestSummary generate(@Valid @RequestBody ExamDtos.GenerateTestRequest request) {
        return service.generate(request);
    }

    @GetMapping
    public List<ExamDtos.TestSummary> list(@RequestParam String examType) { return service.list(examType); }

    @GetMapping("/{id}")
    public ExamDtos.TestDetails get(@PathVariable Long id) { return service.get(id); }

    @PostMapping("/{id}/submit")
    public ExamDtos.TestResult submit(@PathVariable Long id, @Valid @RequestBody ExamDtos.SubmitRequest request) {
        return service.submit(id, request);
    }
}
