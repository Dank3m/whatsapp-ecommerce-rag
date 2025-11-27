package com.ecommerce.whatsapp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class EmbeddingService {

    @Value("${huggingface.api.key}")
    private String apiKey;

    @Value("${huggingface.api.url}")
    private String apiUrl;

    @Value("${huggingface.embedding.dimension}")
    private int embeddingDimension;

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public EmbeddingService() {
        this.httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Generate embedding for a single text
     */
    public float[] generateEmbedding(String text) {
        if (text == null || text.trim().isEmpty()) {
            log.warn("Empty text provided for embedding generation");
            return createZeroVector();
        }

        try {
            // Prepare request body
            RequestBody requestBody = RequestBody.create(
                MediaType.parse("application/json"),
                objectMapper.writeValueAsString(new EmbeddingRequest(text))
            );

            // Build request
            Request request = new Request.Builder()
                .url(apiUrl)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(requestBody)
                .build();

            // Execute request
            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    log.error("HuggingFace API error: {} - {}", response.code(), response.message());
                    return createZeroVector();
                }

                String responseBody = response.body().string();
                
                // Parse response - HuggingFace returns array of floats
                float[] embedding = objectMapper.readValue(responseBody, float[].class);
                
                log.debug("Generated embedding with {} dimensions", embedding.length);
                return embedding;
            }

        } catch (IOException e) {
            log.error("Error generating embedding: {}", e.getMessage(), e);
            return createZeroVector();
        }
    }

    /**
     * Generate embeddings for multiple texts (batch)
     */
    public List<float[]> generateEmbeddings(List<String> texts) {
        List<float[]> embeddings = new ArrayList<>();
        
        for (String text : texts) {
            embeddings.add(generateEmbedding(text));
        }
        
        return embeddings;
    }

    /**
     * Create a text representation for embedding from product
     */
    public String createProductEmbeddingText(String name, String brand, String processor, 
                                            String ram, String storage, String gpu, 
                                            String description) {
        StringBuilder text = new StringBuilder();
        
        text.append(name).append(" ");
        text.append(brand).append(" laptop ");
        
        if (processor != null) {
            text.append(processor).append(" processor ");
        }
        
        if (ram != null) {
            text.append(ram).append("GB RAM ");
        }
        
        if (storage != null) {
            text.append(storage).append("GB storage ");
        }
        
        if (gpu != null) {
            text.append(gpu).append(" graphics ");
        }
        
        if (description != null) {
            text.append(description);
        }
        
        return text.toString();
    }

    /**
     * Calculate cosine similarity between two vectors
     */
    public double cosineSimilarity(float[] vectorA, float[] vectorB) {
        if (vectorA.length != vectorB.length) {
            throw new IllegalArgumentException("Vectors must have the same length");
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += Math.pow(vectorA[i], 2);
            normB += Math.pow(vectorB[i], 2);
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /**
     * Create zero vector as fallback
     */
    private float[] createZeroVector() {
        return new float[embeddingDimension];
    }

    /**
     * Request class for HuggingFace API
     */
    private static class EmbeddingRequest {
        public String inputs;

        public EmbeddingRequest(String inputs) {
            this.inputs = inputs;
        }
    }
}
