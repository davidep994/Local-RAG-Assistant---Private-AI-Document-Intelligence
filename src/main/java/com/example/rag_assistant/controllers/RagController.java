package com.example.rag_assistant.controllers;

import com.example.rag_assistant.services.RagService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    // Apuntamos a un PDF estático en nuestra carpeta de recursos (resources/manual.pdf)
    @Value("classpath:manual.pdf")
    private Resource manualPdf;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @GetMapping("/ingest")
    public ResponseEntity<String> ingestDocument() {
        String result = ragService.ingestPdf(manualPdf);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/ask")
    public ResponseEntity<String> askQuestion(@RequestParam String question) {
        String answer = ragService.askQuestion(question);
        return ResponseEntity.ok(answer);
    }
}