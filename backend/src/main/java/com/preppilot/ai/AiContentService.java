package com.preppilot.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AiContentService {
    private static final Logger log = LoggerFactory.getLogger(AiContentService.class);
    private final ChatClient chatClient;

    public AiContentService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public Optional<String> generate(String systemPrompt, String userPrompt) {
        try {
            String response = chatClient.prompt()
                    .system(systemPrompt)
                    .user(userPrompt)
                    .call()
                    .content();
            if (response == null || response.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(response.trim());
        } catch (Exception ex) {
            log.warn("Ollama generation failed; using the platform fallback. Cause: {}", ex.getMessage());
            return Optional.empty();
        }
    }
}
