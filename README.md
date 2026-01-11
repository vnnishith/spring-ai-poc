# RAG Knowledge Assistant (Spring Boot + Spring AI + Ollama + PGVector)

A **portfolio-ready Retrieval-Augmented Generation (RAG)** backend built with **Spring Boot** and **Spring AI**.

- ✅ Upload documents (PDF/TXT/MD)
- ✅ Automatically chunk + embed + store in **PostgreSQL + pgvector**
- ✅ Ask questions and get grounded answers (RAG)
- ✅ Returns **citations** (which chunks were retrieved)

## Tech Stack

- Java 21, Spring Boot 3.x
- Spring AI (ChatClient, QuestionAnswerAdvisor, VectorStore)
- Ollama (local LLM + local embedding model)
- PostgreSQL + pgvector (vector database)

## Prerequisites

1. Install **Ollama** and pull models:

```bash
ollama pull llama3.1
ollama pull nomic-embed-text
```

2. Start Postgres + pgvector:

```bash
cd infra
docker compose up -d
```

## Run the backend

```bash
cd backend
mvn spring-boot:run
```

Backend runs on `http://localhost:8080`.

## API

### Upload a document

```bash
curl -F "file=@../README.md" http://localhost:8080/api/v1/documents
```

### List documents

```bash
curl http://localhost:8080/api/v1/documents
```

### Ask a question

```bash
curl -X POST http://localhost:8080/api/v1/chat/query \
  -H "Content-Type: application/json" \
  -d '{"question":"What does this project do?"}'
```

## Notes

- Vector store table is created by Spring AI when `spring.ai.vectorstore.pgvector.initialize-schema=true`.
- We store document metadata/status in a separate `documents` table.

## License

MIT
