package com.garsolutions.localai.controller;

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
@RequestMapping("local/ai")
@Slf4j
public class AiController {

    private final ChatClient chatClient;
    private final SessionService sessionService;

    public AiController(ChatClient.Builder builder, SessionService sessionService, DateTimeTools dateTimeTools) {
        this.sessionService = sessionService;
        this.chatClient = builder
                .defaultSystem("""
                        You are a helpful software engineering assistant.
                        """)
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .memory(memory -> memory.eventFilter(EventFilter.lastN(10)))
                        .build()
                )
                .defaultTools(dateTimeTools)
                .build();
    }

    // Request & Response DTOs using Java 27 Records
    public record PromptRequest(String prompt) {
    }

    public record AiResponse(
            String intent,
            String reply,
            List<String> suggestions
    ) {
    }

    @PostMapping("/chat")
    public String chat(
            @RequestHeader(value = CONVERSATION_ID_HEADER, defaultValue = "default-chat-session") String sessionId,
            @RequestBody PromptRequest request) {
        log.info("chatting with local ai");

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
    public AiResponse reviewCode(
            @RequestHeader(value = CONVERSATION_ID_HEADER, defaultValue = "default-ask-session") String sessionId,
            @RequestBody PromptRequest request) {
        log.info("local ai returning structured output");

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
