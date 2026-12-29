package com.garsolutions.localai.dto;

import java.util.List;

public record AiResponse(
        String intent,
        String reply,
        List<String> suggestions
) {
}
