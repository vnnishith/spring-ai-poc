package com.example.rag.rag;

import com.example.rag.rag.dto.ChatRequest;
import com.example.rag.rag.dto.ChatResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/chat")
public class RagController {

    private final RagService service;

    public RagController(RagService service) {
        this.service = service;
    }

    @PostMapping("/query")
    public ChatResponse query(@RequestBody @Valid ChatRequest req) {
        return service.ask(req.question());
    }
}
