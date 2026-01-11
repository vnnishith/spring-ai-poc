package com.example.rag.documents;

import jakarta.validation.constraints.NotNull;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    private final DocumentService service;

    public DocumentController(DocumentService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> upload(@RequestPart("file") @NotNull MultipartFile file) {
        var doc = service.uploadAndIngest(file);
        return Map.of(
                "documentId", doc.id(),
                "status", doc.status().name(),
                "filename", doc.filename()
        );
    }

    @GetMapping
    public List<DocumentInfo> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public DocumentInfo get(@PathVariable UUID id) {
        return service.get(id).orElseThrow(() -> new IllegalArgumentException("Document not found: " + id));
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable UUID id) {
        service.delete(id);
        return Map.of("deleted", true, "documentId", id);
    }
}
