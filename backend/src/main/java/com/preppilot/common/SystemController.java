package com.preppilot.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/system")
public class SystemController {
    private final String chatModel;
    private final String embeddingModel;

    public SystemController(@Value("${spring.ai.ollama.chat.model}") String chatModel,
                            @Value("${spring.ai.ollama.embedding.model}") String embeddingModel) {
        this.chatModel = chatModel;
        this.embeddingModel = embeddingModel;
    }

    @GetMapping("/config")
    public Map<String, String> config() {
        return Map.of("platform", "PrepPilot AI", "chatModel", chatModel,
                "embeddingModel", embeddingModel, "aiProvider", "Ollama local");
    }
}
