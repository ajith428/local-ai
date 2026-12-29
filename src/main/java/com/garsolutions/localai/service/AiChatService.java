package com.garsolutions.localai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class AiChatService {

    private final ChatClient qwenChatClient;
    private final ChatClient qwenCoderChatClient;
    private final ChatClient gemma4ChatClient;

    public AiChatService(@Qualifier("qwenChatClient") ChatClient qwenChatClient,
                         @Qualifier("qwenCoderChatClient") ChatClient qwenCoderChatClient,
                         @Qualifier("gemma4ChatClient") ChatClient gemma4ChatClient) {
        this.qwenChatClient = qwenChatClient;
        this.qwenCoderChatClient = qwenCoderChatClient;
        this.gemma4ChatClient = gemma4ChatClient;
    }

    public ChatClient getChatClient(String model) {
        return switch (model) {
            case "qwen" -> qwenChatClient;
            case "qwen-coder" -> qwenCoderChatClient;
            case "gemma4" -> gemma4ChatClient;
            default -> throw new IllegalArgumentException(model + " is not supported.");
        };
    }


}
