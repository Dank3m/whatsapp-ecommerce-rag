package com.ecommerce.whatsapp.service;

import com.ecommerce.whatsapp.dto.GroqRequest;
import com.ecommerce.whatsapp.dto.GroqResponse;
import com.ecommerce.whatsapp.dto.ProductSpecs;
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
public class GroqService {

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String apiUrl;

    @Value("${groq.model}")
    private String model;

    @Value("${groq.max.tokens}")
    private Integer maxTokens;

    @Value("${groq.temperature}")
    private Double temperature;

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GroqService() {
        this.httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Extract product specifications from user query
     */
    public ProductSpecs extractSpecs(String userMessage) {
        String prompt = String.format("""
            Extract laptop specifications from the user's query. Return ONLY valid JSON with these fields (use null for missing values):
            {
              "brand": "string or null",
              "processor": "string or null",
              "min_ram_gb": number or null,
              "min_storage_gb": number or null,
              "storage_type": "SSD" or "HDD" or null,
              "gpu": "string or null",
              "min_screen_size": number or null,
              "max_price": number or null,
              "min_price": number or null,
              "purpose": "gaming", "business", "student", "creative" or null,
              "min_rating": number or null
            }
            
            User query: "%s"
            
            Return ONLY the JSON object, no explanation.
            """, userMessage);

        try {
            String response = callGroqApi(prompt, 0.3);
            
            // Clean response (remove markdown code blocks if present)
            response = response.trim()
                .replaceAll("```json\\n?", "")
                .replaceAll("```\\n?", "")
                .trim();
            
            return objectMapper.readValue(response, ProductSpecs.class);
            
        } catch (Exception e) {
            log.error("Error extracting specs: {}", e.getMessage(), e);
            return new ProductSpecs(); // Return empty specs
        }
    }

    /**
     * Generate response with product recommendations
     */
    public String generateResponse(String userMessage, String productContext, String conversationHistory) {
        String prompt = String.format("""
            You are a helpful and friendly laptop shopping assistant on WhatsApp. Your goal is to help users find the perfect laptop.
            
            Conversation History:
            %s
            
            User's Latest Message: "%s"
            
            Available Products:
            %s
            
            Instructions:
            1. Be conversational and friendly (you're chatting on WhatsApp!)
            2. If products match the criteria, recommend 2-3 best options with brief reasons
            3. Format your response for WhatsApp (use emojis sparingly, keep it readable)
            4. Include price and key specs for each recommendation
            5. If no perfect matches, suggest closest alternatives
            6. Ask if they want more details or have other requirements
            7. Keep responses concise (under 500 characters if possible)
            8. Don't use asterisks for bold - WhatsApp will format it
            
            Provide your response:
            """, 
            conversationHistory != null ? conversationHistory : "No previous conversation",
            userMessage, 
            productContext);

        try {
            return callGroqApi(prompt, temperature);
        } catch (Exception e) {
            log.error("Error generating response: {}", e.getMessage(), e);
            return "Sorry, I'm having trouble processing your request right now. Please try again in a moment! 😊";
        }
    }

    /**
     * Determine if message is a greeting or general query
     */
    public boolean isGreeting(String message) {
        String lowerMessage = message.toLowerCase();
        return lowerMessage.matches(".*(hi|hello|hey|greetings|good morning|good afternoon|good evening).*");
    }

    /**
     * Generate greeting response
     */
    public String generateGreeting(String userName) {
        return String.format("""
            Hi there! 👋 Welcome to our laptop store!
            
            I'm here to help you find the perfect laptop. You can tell me what you're looking for, like:
            
            • "I need a gaming laptop under $1500"
            • "Show me laptops with 16GB RAM"
            • "I want a MacBook for video editing"
            • "Best laptop for students under $600"
            
            What kind of laptop are you interested in?
            """);
    }

    /**
     * Handle out-of-scope queries
     */
    public String handleOutOfScope(String userMessage) {
        String prompt = String.format("""
            The user asked: "%s"
            
            This seems outside the scope of laptop shopping. Politely redirect them back to laptop recommendations.
            Keep it friendly and brief (under 150 characters).
            """, userMessage);

        try {
            return callGroqApi(prompt, 0.5);
        } catch (Exception e) {
            return "I specialize in helping you find laptops! Is there a laptop you'd like to know about? 💻";
        }
    }

    /**
     * Call Groq API with given prompt
     */
    private String callGroqApi(String prompt, Double temp) throws IOException {
        // Create messages list
        List<GroqRequest.Message> messages = new ArrayList<>();
        messages.add(new GroqRequest.Message("user", prompt));

        // Create request
        GroqRequest groqRequest = new GroqRequest(
            model,
            messages,
            temp,
            maxTokens
        );

        // Serialize to JSON
        String jsonBody = objectMapper.writeValueAsString(groqRequest);

        // Create HTTP request
        RequestBody requestBody = RequestBody.create(
            MediaType.parse("application/json"),
            jsonBody
        );

        Request request = new Request.Builder()
            .url(apiUrl)
            .addHeader("Authorization", "Bearer " + apiKey)
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build();

        // Execute request
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No error body";
                log.error("Groq API error: {} - {} - {}", response.code(), response.message(), errorBody);
                throw new IOException("Groq API request failed: " + response.code());
            }

            String responseBody = response.body().string();
            GroqResponse groqResponse = objectMapper.readValue(responseBody, GroqResponse.class);
            
            String content = groqResponse.getContent();
            if (content == null) {
                throw new IOException("No content in Groq response");
            }
            
            log.debug("Groq API call successful. Tokens used: {}", 
                groqResponse.getUsage() != null ? groqResponse.getUsage().getTotalTokens() : "unknown");
            
            return content;
        }
    }
}
