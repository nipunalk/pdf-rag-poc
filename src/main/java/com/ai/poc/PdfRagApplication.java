package com.ai.poc;

import com.ai.poc.config.GeminiProperties;
import com.ai.poc.config.PdfProperties;
import com.ai.poc.model.DocumentChunk;
import com.ai.poc.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Slf4j
@SpringBootApplication
public class PdfRagApplication {

    public static void main(String[] args) {
        SpringApplication.run(PdfRagApplication.class, args);
    }
}

@Slf4j
@Component
class RagApplicationRunner implements CommandLineRunner {

    private final PdfExtractionService pdfExtractor;
    private final ChunkingService chunkingService;
    private final RagService ragService;
    private final PdfProperties pdfProperties;
    private final GeminiProperties geminiProperties;

    public RagApplicationRunner(PdfExtractionService pdfExtractor,
                                ChunkingService chunkingService,
                                RagService ragService,
                                PdfProperties pdfProperties,
                                GeminiProperties geminiProperties) {
        this.pdfExtractor = pdfExtractor;
        this.chunkingService = chunkingService;
        this.ragService = ragService;
        this.pdfProperties = pdfProperties;
        this.geminiProperties = geminiProperties;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting PDF RAG Application");

        // Validate API key
        if ("YOUR_GEMINI_API_KEY_HERE".equals(geminiProperties.getKey())) {
            log.error("Please set your Gemini API key in src/main/resources/application.yml");
            return;
        }

        // Extract text from PDF
        log.info("=== PDF Text Extraction ===");
        log.info("Extracting text from PDF: {}", pdfProperties.getResourcePath());
        String pdfText = pdfExtractor.extractText(pdfProperties.getResourcePath());
        log.info("Extracted {} characters from PDF", pdfText.length());

        // Chunk the text
        log.info("Chunking document text");
        List<DocumentChunk> chunks = chunkingService.chunkText(pdfText);
        log.info("Created {} chunks", chunks.size());

        // Index the document
        log.info("=== Indexing Document ===");
        log.info("Generating embeddings for {} chunks...", chunks.size());
        log.info("This may take a moment...");
        ragService.indexDocument(chunks);
        log.info("Indexing complete!");

        // Interactive Q&A
        log.info("=== RAG Question Answering System ===");
        log.info("Ask questions about the document (type 'exit' to quit)");

        // Run demo queries
        log.info("Running demo queries...");
        runDemoQueries(ragService);

        // Interactive mode
        log.info("=== Interactive Mode ===");
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("\nYour question: ");
                String question = scanner.nextLine().trim();

                if (question.equalsIgnoreCase("exit") || question.equalsIgnoreCase("quit")) {
                    log.info("User exited interactive mode");
                    System.out.println("Goodbye!");
                    break;
                }

                if (question.isEmpty()) {
                    continue;
                }

                log.info("Processing user query: {}", question);
                String answer = ragService.query(question);
                System.out.println("\nAnswer: " + answer);
            }
        }
    }

    private void runDemoQueries(RagService ragService) {
        String[] demoQuestions = {
                "What is the main topic of this document?",
                "Can you summarize the key points?",
                "What are the important concepts mentioned?"
        };

        for (String question : demoQuestions) {
            log.info("Demo Q: {}", question);
            try {
                String answer = ragService.query(question);
                log.info("Demo A: {}", answer);
            } catch (Exception e) {
                log.error("Error processing demo question: {}", e.getMessage(), e);
            }
        }
    }
}
