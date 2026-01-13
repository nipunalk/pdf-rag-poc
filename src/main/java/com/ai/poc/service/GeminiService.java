package com.ai.poc.service;

import com.ai.poc.config.GeminiProperties;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class GeminiService {
    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final String embeddingModel;
    private final OkHttpClient client;
    private final Gson gson;

    public GeminiService(GeminiProperties geminiProperties) {
        this.apiKey = geminiProperties.getKey();
        this.baseUrl = geminiProperties.getBaseUrl();
        this.model = geminiProperties.getModel();
        this.embeddingModel = geminiProperties.getEmbeddingModel();
        this.gson = new Gson();
        this.client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();

        log.info("Initialized GeminiService with model={}, embeddingModel={}",
                model, embeddingModel);
    }

    public double[] generateEmbedding(String text) {
        try {
            String url = baseUrl + "/models/" + embeddingModel + ":embedContent?key=" + apiKey;

            JsonObject requestBody = new JsonObject();
            JsonObject content = new JsonObject();
            JsonArray parts = new JsonArray();
            JsonObject part = new JsonObject();
            part.addProperty("text", text);
            parts.add(part);
            content.add("parts", parts);
            requestBody.add("content", content);

            RequestBody body = RequestBody.create(
                    gson.toJson(requestBody),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(url)
                    .post(body)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "No error body";
                    throw new IOException("Embedding request failed: " + response.code() + " - " + errorBody);
                }

                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                JsonObject embedding = jsonResponse.getAsJsonObject("embedding");
                JsonArray values = embedding.getAsJsonArray("values");

                double[] result = new double[values.size()];
                for (int i = 0; i < values.size(); i++) {
                    result[i] = values.get(i).getAsDouble();
                }

                return result;
            }
        } catch (Exception e) {
            log.error("Failed to generate embedding", e);
            throw new RuntimeException("Failed to generate embedding", e);
        }
    }

    public String generateAnswer(String question, List<String> contextChunks) {
        try {
            String url = baseUrl + "/models/" + model + ":generateContent?key=" + apiKey;

            // Build context from chunks
            StringBuilder contextBuilder = new StringBuilder();
            contextBuilder.append("Context from the document:\n\n");
            for (int i = 0; i < contextChunks.size(); i++) {
                contextBuilder.append("Section ").append(i + 1).append(":\n");
                contextBuilder.append(contextChunks.get(i)).append("\n\n");
            }

            String prompt = contextBuilder.toString() +
                    "Based on the context above, please answer the following question. " +
                    "If the answer cannot be found in the context, say so.\n\n" +
                    "Question: " + question;

            JsonObject requestBody = new JsonObject();
            JsonArray contents = new JsonArray();
            JsonObject content = new JsonObject();
            JsonArray parts = new JsonArray();
            JsonObject part = new JsonObject();
            part.addProperty("text", prompt);
            parts.add(part);
            content.add("parts", parts);
            contents.add(content);
            requestBody.add("contents", contents);

            RequestBody body = RequestBody.create(
                    gson.toJson(requestBody),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(url)
                    .post(body)
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "No error body";
                    throw new IOException("Generate content request failed: " + response.code() + " - " + errorBody);
                }

                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);

                JsonArray candidates = jsonResponse.getAsJsonArray("candidates");
                if (candidates != null && !candidates.isEmpty()) {
                    JsonObject candidate = candidates.get(0).getAsJsonObject();
                    JsonObject contentObj = candidate.getAsJsonObject("content");
                    JsonArray partsArray = contentObj.getAsJsonArray("parts");
                    if (partsArray != null && !partsArray.isEmpty()) {
                        return partsArray.get(0).getAsJsonObject().get("text").getAsString();
                    }
                }

                return "No answer generated";
            }
        } catch (Exception e) {
            log.error("Failed to generate answer", e);
            throw new RuntimeException("Failed to generate answer", e);
        }
    }
}
