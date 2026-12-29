package com.garsolutions.localai.config;

import com.garsolutions.localai.tools.DateTimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AiChatConfig {

    private final SessionService sessionService;

    public AiChatConfig(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Bean("qwenChatClient")
    @Primary
    ChatClient qwenChatClient(ChatClient.Builder builder, DateTimeTools dateTimeTools) {
        return builder
                .defaultOptions(OllamaChatOptions
                        .builder()
                        .model("qwen3.5:9b")
                        .temperature(0.2)
                )
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .memory(memory -> memory.eventFilter(EventFilter.lastN(10)))
                        .build()
                )
                .defaultTools(dateTimeTools)
                .build();
    }

    @Bean("qwenCoderChatClient")
    ChatClient qwenCoderChatClient(ChatClient.Builder builder, DateTimeTools dateTimeTools) {
        return builder
                .defaultOptions(OllamaChatOptions
                        .builder()
                        .model("qwen2.5-coder:7b")
                        .temperature(0.1)
                )
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .memory(memory -> memory.eventFilter(EventFilter.lastN(10)))
                        .build()
                )
                .defaultTools(dateTimeTools)
                .build();
    }

    @Bean("gemma4ChatClient")
    ChatClient gemma4ChatClient(ChatClient.Builder builder, DateTimeTools dateTimeTools) {
        return builder
                .defaultOptions(OllamaChatOptions
                        .builder()
                        .model("gemma4:e4b-it-qat")
                        .temperature(0.1)
                )
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .memory(memory -> memory.eventFilter(EventFilter.lastN(10)))
                        .build()
                )
                .defaultTools(dateTimeTools)
                .build();
    }

}
