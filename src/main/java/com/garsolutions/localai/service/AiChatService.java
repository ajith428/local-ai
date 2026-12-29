package com.garsolutions.localai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AiChatService {

    private final Map<String, ChatClient> chatClients;

    public AiChatService(Map<String, ChatClient> chatClients) {
        this.chatClients = chatClients;
    }

    public ChatClient getChatClient(String model) {
        ChatClient chatClient = chatClients.get(model);

        if (chatClient == null) {
            throw new IllegalArgumentException(model + " is not supported.");
        }

        return chatClient;
    }

}
