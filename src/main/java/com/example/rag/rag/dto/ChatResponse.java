package com.example.rag.rag.dto;

import java.util.List;

public record ChatResponse(String answer, List<Citation> citations) {}
