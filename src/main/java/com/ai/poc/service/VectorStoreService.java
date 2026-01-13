package com.ai.poc.service;

import com.ai.poc.model.DocumentChunk;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
public class VectorStoreService {
    private final List<DocumentChunk> chunks = new ArrayList<>();

    public void addChunks(List<DocumentChunk> newChunks) {
        chunks.addAll(newChunks);
        log.info("Added {} chunks to vector store. Total chunks: {}", newChunks.size(), chunks.size());
    }

    public List<DocumentChunk> findSimilar(double[] queryEmbedding, int topK) {
        return chunks.stream()
                .filter(chunk -> chunk.getEmbedding() != null)
                .map(chunk -> {
                    double similarity = cosineSimilarity(queryEmbedding, chunk.getEmbedding());
                    return new ScoredChunk(chunk, similarity);
                })
                .sorted(Comparator.comparingDouble(ScoredChunk::score).reversed())
                .limit(topK)
                .map(ScoredChunk::chunk)
                .toList();
    }

    private double cosineSimilarity(double[] vectorA, double[] vectorB) {
        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException("Vectors must have the same length");
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += vectorA[i] * vectorA[i];
            normB += vectorB[i] * vectorB[i];
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public void clear() {
        chunks.clear();
        log.info("Cleared vector store");
    }

    public int size() {
        return chunks.size();
    }

    private record ScoredChunk(DocumentChunk chunk, double score) {}
}
