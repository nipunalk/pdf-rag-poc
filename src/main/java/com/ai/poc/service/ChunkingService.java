package com.ai.poc.service;

import com.ai.poc.config.RagProperties;
import com.ai.poc.model.DocumentChunk;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ChunkingService {

    // Approx tokens per chunk (NOT characters)
    private final int maxTokens;
    private final int overlapTokens;

    // Rough approximation: 1 token ≈ 4 chars (works well in practice)
    private static final int CHARS_PER_TOKEN = 4;

    public ChunkingService(RagProperties ragProperties) {
        this.maxTokens = ragProperties.getChunkSize();
        this.overlapTokens = ragProperties.getChunkOverlap();

        if (overlapTokens >= maxTokens) {
            throw new IllegalArgumentException("overlapTokens must be < maxTokens");
        }

        log.info("Initialized ChunkingService with maxTokens={}, overlapTokens={}",
                maxTokens, overlapTokens);
    }

    public List<DocumentChunk> chunkText(String text) {
        List<DocumentChunk> chunks = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return chunks;
        }

        List<String> sentences = splitIntoSentences(normalizeText(text));

        StringBuilder currentChunk = new StringBuilder();
        int currentTokens = 0;
        int chunkIndex = 0;

        for (String sentence : sentences) {
            int sentenceTokens = estimateTokens(sentence);

            // If sentence alone exceeds maxTokens, force split
            if (sentenceTokens > maxTokens) {
                flushChunk(chunks, currentChunk, chunkIndex++);
                chunks.add(new DocumentChunk(sentence, chunkIndex++));
                continue;
            }

            if (currentTokens + sentenceTokens > maxTokens) {
                flushChunk(chunks, currentChunk, chunkIndex++);

                // Add overlap from previous chunk
                currentChunk = new StringBuilder(
                        extractOverlap(currentChunk.toString())
                );
                currentTokens = estimateTokens(currentChunk.toString());
            }

            currentChunk.append(sentence).append(" ");
            currentTokens += sentenceTokens;
        }

        flushChunk(chunks, currentChunk, chunkIndex);

        log.info("Created {} chunks (maxTokens={}, overlapTokens={})",
                chunks.size(), maxTokens, overlapTokens);

        return chunks;
    }

    /* ---------------- Helper Methods ---------------- */

    private void flushChunk(List<DocumentChunk> chunks,
                            StringBuilder chunk,
                            int chunkIndex) {
        if (!chunk.isEmpty()) {
            chunks.add(new DocumentChunk(chunk.toString().trim(), chunkIndex));
            chunk.setLength(0);
        }
    }

    private int estimateTokens(String text) {
        return Math.max(1, text.length() / CHARS_PER_TOKEN);
    }

    /**
     * Extract overlap based on tokens (approx)
     */
    private String extractOverlap(String previousChunk) {
        int overlapChars = overlapTokens * CHARS_PER_TOKEN;
        if (previousChunk.length() <= overlapChars) {
            return previousChunk;
        }
        return previousChunk.substring(previousChunk.length() - overlapChars);
    }

    /**
     * Very fast sentence splitter suitable for RAG
     */
    private List<String> splitIntoSentences(String text) {
        List<String> sentences = new ArrayList<>();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            sb.append(c);

            if (isSentenceEnd(text, i)) {
                sentences.add(sb.toString().trim());
                sb.setLength(0);
            }
        }

        if (!sb.isEmpty()) {
            sentences.add(sb.toString().trim());
        }

        return sentences;
    }

    private boolean isSentenceEnd(String text, int index) {
        char c = text.charAt(index);

        if (c != '.' && c != '?' && c != '!') {
            return false;
        }

        // Avoid abbreviations and decimals
        if (index > 0 && index < text.length() - 1) {
            char prev = text.charAt(index - 1);
            char next = text.charAt(index + 1);
            if (Character.isDigit(prev) && Character.isDigit(next)) {
                return false;
            }
        }

        return index == text.length() - 1 ||
                Character.isWhitespace(text.charAt(index + 1));
    }

    private String normalizeText(String text) {
        return text
                .replaceAll("\\s+", " ")
                .replaceAll("\\u00A0", " ")
                .trim();
    }
}
