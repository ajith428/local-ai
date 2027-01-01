package com.garsolutions.localai.controller;

import com.garsolutions.localai.service.OllamaModelService;
import org.springframework.ai.ollama.api.OllamaApi.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("ai/ollama")
public class OllamaController {

    private final OllamaModelService ollamaModelService;

    public OllamaController(OllamaModelService ollamaModelService) {
        this.ollamaModelService = ollamaModelService;
    }

    @GetMapping("models")
    public List<Model> getCurrentOllamaModels() {
        return ollamaModelService.getOllamaModels();
    }
}
