package com.example.rag.documents;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DocumentRepository {

    private final JdbcTemplate jdbc;

    public DocumentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public UUID insert(String filename, String contentType, DocumentStatus status) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO documents(id, filename, content_type, status)
                VALUES (?, ?, ?, ?)
                """, id, filename, contentType, status.name());
        return id;
    }

    public void updateStatus(UUID id, DocumentStatus status, String errorMessage) {
        jdbc.update("""
                UPDATE documents
                SET status = ?, error_message = ?
                WHERE id = ?
                """, status.name(), errorMessage, id);
    }

    public Optional<DocumentInfo> findById(UUID id) {
        List<DocumentInfo> list = jdbc.query("""
                SELECT id, filename, content_type, status, created_at, error_message
                FROM documents
                WHERE id = ?
                """, (rs, rn) -> new DocumentInfo(
                UUID.fromString(rs.getString("id")),
                rs.getString("filename"),
                rs.getString("content_type"),
                DocumentStatus.valueOf(rs.getString("status")),
                rs.getObject("created_at", java.time.OffsetDateTime.class),
                rs.getString("error_message")
        ), id);
        return list.stream().findFirst();
    }

    public List<DocumentInfo> findAll() {
        return jdbc.query("""
                SELECT id, filename, content_type, status, created_at, error_message
                FROM documents
                ORDER BY created_at DESC
                """, (rs, rn) -> new DocumentInfo(
                UUID.fromString(rs.getString("id")),
                rs.getString("filename"),
                rs.getString("content_type"),
                DocumentStatus.valueOf(rs.getString("status")),
                rs.getObject("created_at", java.time.OffsetDateTime.class),
                rs.getString("error_message")
        ));
    }

    public void delete(UUID id) {
        jdbc.update("DELETE FROM documents WHERE id = ?", id);
    }
}
