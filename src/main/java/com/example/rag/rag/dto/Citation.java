package com.example.rag.rag.dto;

import java.util.Map;

public record Citation(
        String id,
        double score,
        String textPreview,
        Map<String, Object> metadata
) {}
