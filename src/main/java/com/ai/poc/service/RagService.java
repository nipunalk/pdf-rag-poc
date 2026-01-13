package com.ai.poc.service;

import com.ai.poc.config.RagProperties;
import com.ai.poc.model.DocumentChunk;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class RagService {
    private final GeminiService geminiService;
    private final VectorStoreService vectorStore;
    private final int topKResults;

    public RagService(GeminiService geminiService,
                      VectorStoreService vectorStore,
                      RagProperties ragProperties) {
        this.geminiService = geminiService;
        this.vectorStore = vectorStore;
        this.topKResults = ragProperties.getTopKResults();

        log.info("Initialized RagService with topKResults={}", topKResults);
    }

    public void indexDocument(List<DocumentChunk> chunks) {
        log.info("Indexing {} chunks...", chunks.size());

        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk chunk = chunks.get(i);
            log.info("Generating embedding for chunk {}/{}", i + 1, chunks.size());

            double[] embedding = geminiService.generateEmbedding(chunk.getText());
            chunk.setEmbedding(embedding);

            // Small delay to avoid rate limiting
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        vectorStore.addChunks(chunks);
        log.info("Indexing complete. Total chunks in store: {}", vectorStore.size());
    }

    public String query(String question) {
        log.info("Processing query: {}", question);

        // Generate embedding for the question
        double[] questionEmbedding = geminiService.generateEmbedding(question);

        // Find similar chunks
        List<DocumentChunk> relevantChunks = vectorStore.findSimilar(questionEmbedding, topKResults);

        if (relevantChunks.isEmpty()) {
            return "No relevant information found in the document.";
        }

        log.info("Found {} relevant chunks", relevantChunks.size());

        // Extract text from chunks
        List<String> contextTexts = relevantChunks.stream()
                .map(DocumentChunk::getText)
                .toList();

        // Generate answer using Gemini
        String answer = geminiService.generateAnswer(question, contextTexts);

        log.info("Answer generated successfully");
        return answer;
    }
}
