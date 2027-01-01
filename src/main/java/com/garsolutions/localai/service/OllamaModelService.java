package com.garsolutions.localai.service;

import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaApi.ListModelResponse;
import org.springframework.ai.ollama.api.OllamaApi.Model;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OllamaModelService {

    private final OllamaApi ollamaApi;

    public OllamaModelService(OllamaApi ollamaApi) {
        this.ollamaApi = ollamaApi;
    }

    public List<Model> getOllamaModels() {
        ListModelResponse listModelResponse = ollamaApi.listModels();
        List<Model> models = listModelResponse.models();

        return models;
    }
}
