package com.example.rag.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class TextExtractor {

    private TextExtractor() {}

    public static String extractText(MultipartFile file) throws Exception {
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        String ct = file.getContentType() == null ? "" : file.getContentType().toLowerCase();

        boolean isPdf = ct.contains("pdf") || filename.endsWith(".pdf");
        if (isPdf) {
            try (InputStream in = file.getInputStream(); PDDocument doc = PDDocument.load(in)) {
                return new PDFTextStripper().getText(doc);
            }
        }
        // TXT/MD fallback
        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }
}
