package com.example.rag.documents;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DocumentInfo(
        UUID id,
        String filename,
        String contentType,
        DocumentStatus status,
        OffsetDateTime createdAt,
        String errorMessage
) {}
