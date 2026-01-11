package com.example.rag.rag.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(@NotBlank String question) {}
