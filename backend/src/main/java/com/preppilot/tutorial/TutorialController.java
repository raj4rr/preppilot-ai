package com.preppilot.tutorial;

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
@RequestMapping("/api/tutorials")
public class TutorialController {
    private final TutorialService service;

    public TutorialController(TutorialService service) { this.service = service; }

    @PostMapping("/generate")
    public TutorialDtos.TutorialResponse generate(@Valid @RequestBody TutorialDtos.GenerateRequest request) {
        return service.generate(request);
    }

    @GetMapping
    public List<TutorialDtos.TutorialResponse> list(@RequestParam String examType) {
        return service.list(examType);
    }

    @GetMapping("/{id}")
    public TutorialDtos.TutorialResponse get(@PathVariable Long id) { return service.get(id); }
}
