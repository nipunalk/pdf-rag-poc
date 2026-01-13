package com.ai.poc.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DocumentChunk {
    private String text;
    private double[] embedding;
    private int chunkIndex;

    public DocumentChunk(String text, int chunkIndex) {
        this.text = text;
        this.chunkIndex = chunkIndex;
    }
}
