package com.example.rag.util;

import java.util.ArrayList;
import java.util.List;

public final class TextChunker {

    private TextChunker() {}

    public static List<String> chunk(String text, int chunkSize, int overlap) {
        if (text == null) return List.of();
        String cleaned = text.replaceAll("\\s+", " ").trim();
        if (cleaned.isEmpty()) return List.of();

        List<String> chunks = new ArrayList<>();
        int start = 0;

        while (start < cleaned.length()) {
            int end = Math.min(start + chunkSize, cleaned.length());
            chunks.add(cleaned.substring(start, end));
            if (end == cleaned.length()) break;
            start = Math.max(0, end - overlap);
        }
        return chunks;
    }
}
