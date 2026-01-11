package com.example.rag.rag;

import com.example.rag.rag.dto.Citation;
import com.example.rag.rag.dto.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.document.Document;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final int topK;

    public RagService(ChatClient chatClient,
                      VectorStore vectorStore,
                      @Value("${rag.retrieval.topK:6}") int topK) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
        this.topK = topK;
    }

    public ChatResponse ask(String question) {
        // 1) Retrieve docs for citations (and for transparency)
        List<Document> retrieved = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(topK)
                        .build()
        );

        var citations = retrieved.stream().map(d -> new Citation(
                d.getId(),
                d.getScore() == null ? 0.0 : d.getScore(),
                preview(d.getContent()),
                d.getMetadata()
        )).toList();

        // 2) Use Spring AI QuestionAnswerAdvisor for RAG grounding
        var advisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder().topK(topK).build())
                .build();

        String answer = chatClient.prompt()
                .system("""
You are a knowledge assistant.
Use ONLY the provided context from the documents.
If the answer is not in the context, say: \"I don't know based on the provided documents.\" 
""")
                .advisors(advisor)
                .user(question)
                .call()
                .content();

        return new ChatResponse(answer, citations);
    }

    private String preview(String s) {
        if (s == null) return "";
        String cleaned = s.replaceAll("\\s+", " ").trim();
        return cleaned.length() <= 240 ? cleaned : cleaned.substring(0, 240) + "...";
    }
}
