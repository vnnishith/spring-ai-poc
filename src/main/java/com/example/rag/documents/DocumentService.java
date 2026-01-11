package com.example.rag.documents;

import com.example.rag.util.TextChunker;
import com.example.rag.util.TextExtractor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class DocumentService {

    private final DocumentRepository repo;
    private final VectorStore vectorStore;
    private final int chunkSize;
    private final int chunkOverlap;

    public DocumentService(
            DocumentRepository repo,
            VectorStore vectorStore,
            @Value("${rag.chunking.size:900}") int chunkSize,
            @Value("${rag.chunking.overlap:150}") int chunkOverlap
    ) {
        this.repo = repo;
        this.vectorStore = vectorStore;
        this.chunkSize = chunkSize;
        this.chunkOverlap = chunkOverlap;
    }

    public DocumentInfo uploadAndIngest(MultipartFile file) {
        String filename = Optional.ofNullable(file.getOriginalFilename()).orElse("upload");
        String contentType = file.getContentType();

        UUID docId = repo.insert(filename, contentType, DocumentStatus.PROCESSING);

        try {
            String text = TextExtractor.extractText(file);
            List<String> chunks = TextChunker.chunk(text, chunkSize, chunkOverlap);

            List<Document> docs = new ArrayList<>(chunks.size());
            for (int i = 0; i < chunks.size(); i++) {
                Map<String, Object> md = new HashMap<>();
                md.put("documentId", docId.toString());
                md.put("filename", filename);
                md.put("chunkIndex", i);

                docs.add(new Document(chunks.get(i), md));
            }

            // Spring AI handles: embeddings + writes to pgvector table
            vectorStore.add(docs);

            repo.updateStatus(docId, DocumentStatus.DONE, null);
            return repo.findById(docId).orElseThrow();

        } catch (Exception e) {
            repo.updateStatus(docId, DocumentStatus.FAILED, e.getMessage());
            throw new RuntimeException("Failed to ingest document: " + e.getMessage(), e);
        }
    }

    public List<DocumentInfo> list() {
        return repo.findAll();
    }

    public Optional<DocumentInfo> get(UUID id) {
        return repo.findById(id);
    }

    public void delete(UUID id) {
        // Deletes metadata row; vector store rows remain unless you also filter & delete.
        // For a portfolio project, we keep it simple.
        repo.delete(id);
    }
}
