package com.garsolutions.localai.service;

import com.garsolutions.localai.config.PostgresTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
class AiChatServiceTest {

    private final AiChatService aiChatService;

    @Autowired
    AiChatServiceTest(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @Test
    void getChatClientTest() {

        ChatClient qwenChatClient = aiChatService.getChatClient("qwen3.5_9b");
        ChatClient qwenCoderChatClient = aiChatService.getChatClient("qwen2.5-coder_7b");
        ChatClient gemma4ChatClient = aiChatService.getChatClient("gemma4_e4b-it-qat");

        assertNotSame(qwenChatClient, qwenCoderChatClient);
        assertNotSame(qwenChatClient, gemma4ChatClient);
    }

}