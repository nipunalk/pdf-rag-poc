package com.ai.poc.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.InputStream;

@Slf4j
@Service
public class PdfExtractionService {

    public String extractText(InputStream pdfInputStream) {
        try (PDDocument document = Loader.loadPDF(pdfInputStream.readAllBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            log.info("Extracted {} characters from PDF", text.length());
            return text;
        } catch (Exception e) {
            log.error("Failed to extract text from PDF", e);
            throw new RuntimeException("Failed to extract text from PDF", e);
        }
    }

    public String extractText(String resourcePath) {
        try (InputStream inputStream = getClass().getClassLoader()
                .getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new RuntimeException("PDF file not found: " + resourcePath);
            }
            return extractText(inputStream);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load PDF from resources", e);
        }
    }
}
