package com.garsolutions.localai.controller;

import com.garsolutions.localai.dto.AiResponse;
import com.garsolutions.localai.dto.PromptRequest;
import com.garsolutions.localai.service.AiChatService;
import com.garsolutions.localai.tools.DateTimeTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

import static com.garsolutions.localai.utils.GarConstants.CONVERSATION_ID_HEADER;

@RestController
@RequestMapping("ai/local")
@Slf4j
public class AiController {

    private final AiChatService aiChatService;
    private final SessionService sessionService;

    public AiController(AiChatService aiChatService, SessionService sessionService) {
        this.aiChatService = aiChatService;
        this.sessionService = sessionService;
    }

    @PostMapping("/chat")
    public String chat(
            @RequestHeader(value = CONVERSATION_ID_HEADER, defaultValue = "default-chat-session") String sessionId,
            @RequestBody PromptRequest request) {
        log.info("chatting with local ai");

        ChatClient chatClient = aiChatService.getChatClient(request.model());

        return chatClient.prompt()
                .user(request.prompt())
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();
    }

    /**
     * 2. Token-by-token SSE streaming via Flux (compatible with Spring WebMVC)
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamChat(
            @RequestHeader(value = CONVERSATION_ID_HEADER, defaultValue = "default-stream-session") String sessionId,
            @RequestBody PromptRequest request) {
        log.info("streaming with local ai");

        ChatClient chatClient = aiChatService.getChatClient(request.model());

        return chatClient.prompt()
                .user(request.prompt())
                .advisors(SessionAdvisors.session(sessionId))
                .stream()
                .content();
    }

    /**
     * 3. Structured JSON output mapped directly to a Java 27 Record
     */
    @PostMapping("/structured")
    public AiResponse structuredOutput(
            @RequestHeader(value = CONVERSATION_ID_HEADER, defaultValue = "default-ask-session") String sessionId,
            @RequestBody PromptRequest request) {
        log.info("local ai returning structured output");

        ChatClient chatClient = aiChatService.getChatClient(request.model());

        String currentDateTime = chatClient.prompt()
                .user(request.prompt())
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();

        return chatClient.prompt()
                .user("user prompt: " + request.prompt() + "Assistant answer: " + currentDateTime)
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .entity(AiResponse.class);
    }

    /**
     * 4. Delete a session and all of its stored events from PostgreSQL
     */
    @DeleteMapping("/sessions/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSession(@PathVariable String sessionId) {
        sessionService.delete(sessionId);
    }

}
