package com.garsolutions.localai;

import com.garsolutions.localai.config.OllamaProcessInitializer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LocalAiApplication {

    public static void main(String[] args) {
        var app = new SpringApplication(LocalAiApplication.class);
        app.addInitializers(new OllamaProcessInitializer());
        app.run(args);
    }

}
