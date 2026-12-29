package com.garsolutions.localai.config;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class OllamaProcessInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final URI HEALTH_URI = URI.create("http://127.0.0.1:11434").resolve("/api/version");

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        if (isOllamaRunning()) {
            return;
        }
        try {
            try (Process process = new ProcessBuilder(resolveOllamaBinary(), "serve")
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .redirectError(ProcessBuilder.Redirect.INHERIT)
                    .start()) {

                for (int i = 0; i < 20; i++) {
                    Thread.sleep(500);
                    if (isOllamaRunning()) {
                        return;
                    }
                    if (!process.isAlive()) {
                        throw new IllegalStateException("Ollama exited early with code: " + process.exitValue());
                    }
                }
            }
            throw new IllegalStateException("Ollama started but did not respond on port 11434 within 10s");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to start local Ollama daemon", e);
        }
    }

    private String resolveOllamaBinary() {
        for (String path : List.of(
                "/opt/homebrew/bin/ollama",
                "/usr/local/bin/ollama",
                "/Applications/Ollama.app/Contents/Resources/ollama"
        )) {
            if (new File(path).canExecute()) {
                return path;
            }
        }
        return "ollama";
    }

    private boolean isOllamaRunning() {
        try (var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(1)).build()) {
            var request = HttpRequest.newBuilder(HEALTH_URI).GET().build();
            return client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode() == 200;
        } catch (Exception _) {
            return false;
        }
    }
}