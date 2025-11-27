package com.ecommerce.whatsapp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class WhatsAppService {

    @Value("${waha.api.url}")
    private String wahaApiUrl;

    @Value("${waha.session.name}")
    private String sessionName;

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public WhatsAppService() {
        this.httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Send a text message to a WhatsApp number
     */
    public boolean sendMessage(String phoneNumber, String message) {
        try {
            // Prepare request payload
            Map<String, Object> payload = new HashMap<>();
            payload.put("session", sessionName);
            payload.put("chatId", formatPhoneNumber(phoneNumber));
            payload.put("text", message);

            String jsonPayload = objectMapper.writeValueAsString(payload);

            // Create request
            RequestBody requestBody = RequestBody.create(
                MediaType.parse("application/json"),
                jsonPayload
            );

            Request request = new Request.Builder()
                .url(wahaApiUrl + "/sendText")
                .post(requestBody)
                .addHeader("Content-Type", "application/json")
                .build();

            // Execute request
            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    log.info("Message sent successfully to {}", phoneNumber);
                    return true;
                } else {
                    log.error("Failed to send message to {}: {} - {}", 
                        phoneNumber, response.code(), response.message());
                    return false;
                }
            }

        } catch (IOException e) {
            log.error("Error sending WhatsApp message to {}: {}", phoneNumber, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Send an image with caption
     */
    public boolean sendImage(String phoneNumber, String imageUrl, String caption) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("session", sessionName);
            payload.put("chatId", formatPhoneNumber(phoneNumber));
            
            Map<String, String> file = new HashMap<>();
            file.put("url", imageUrl);
            payload.put("file", file);
            
            if (caption != null && !caption.isEmpty()) {
                payload.put("caption", caption);
            }

            String jsonPayload = objectMapper.writeValueAsString(payload);

            RequestBody requestBody = RequestBody.create(
                MediaType.parse("application/json"),
                jsonPayload
            );

            Request request = new Request.Builder()
                .url(wahaApiUrl + "/sendImage")
                .post(requestBody)
                .addHeader("Content-Type", "application/json")
                .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    log.info("Image sent successfully to {}", phoneNumber);
                    return true;
                } else {
                    log.error("Failed to send image to {}: {} - {}", 
                        phoneNumber, response.code(), response.message());
                    return false;
                }
            }

        } catch (IOException e) {
            log.error("Error sending WhatsApp image to {}: {}", phoneNumber, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Send a typing indicator (shows "typing..." to user)
     */
    public void sendTypingIndicator(String phoneNumber) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("session", sessionName);
            payload.put("chatId", formatPhoneNumber(phoneNumber));

            String jsonPayload = objectMapper.writeValueAsString(payload);

            RequestBody requestBody = RequestBody.create(
                MediaType.parse("application/json"),
                jsonPayload
            );

            Request request = new Request.Builder()
                .url(wahaApiUrl + "/startTyping")
                .post(requestBody)
                .addHeader("Content-Type", "application/json")
                .build();

            httpClient.newCall(request).execute().close();
            
        } catch (Exception e) {
            log.debug("Could not send typing indicator: {}", e.getMessage());
        }
    }

    /**
     * Stop typing indicator
     */
    public void stopTypingIndicator(String phoneNumber) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("session", sessionName);
            payload.put("chatId", formatPhoneNumber(phoneNumber));

            String jsonPayload = objectMapper.writeValueAsString(payload);

            RequestBody requestBody = RequestBody.create(
                MediaType.parse("application/json"),
                jsonPayload
            );

            Request request = new Request.Builder()
                .url(wahaApiUrl + "/stopTyping")
                .post(requestBody)
                .addHeader("Content-Type", "application/json")
                .build();

            httpClient.newCall(request).execute().close();
            
        } catch (Exception e) {
            log.debug("Could not stop typing indicator: {}", e.getMessage());
        }
    }

    /**
     * Get session status
     */
    public boolean isSessionActive() {
        try {
            Request request = new Request.Builder()
                .url(wahaApiUrl + "/sessions/" + sessionName)
                .get()
                .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful()) {
                    String responseBody = response.body().string();
                    Map<String, Object> sessionInfo = objectMapper.readValue(
                        responseBody, 
                        Map.class
                    );
                    
                    String status = (String) sessionInfo.get("status");
                    return "WORKING".equals(status);
                }
            }
        } catch (Exception e) {
            log.error("Error checking session status: {}", e.getMessage());
        }
        
        return false;
    }

    /**
     * Format phone number for WhatsApp (add @c.us suffix if needed)
     */
    private String formatPhoneNumber(String phoneNumber) {
        // Remove any non-digit characters except +
        String cleaned = phoneNumber.replaceAll("[^0-9+]", "");
        
        // Add @c.us suffix if not present
        if (!cleaned.endsWith("@c.us")) {
            // Remove leading + if present
            if (cleaned.startsWith("+")) {
                cleaned = cleaned.substring(1);
            }
            cleaned = cleaned + "@c.us";
        }
        
        return cleaned;
    }

    /**
     * Send a message and simulate typing
     */
    public boolean sendMessageWithTyping(String phoneNumber, String message) {
        sendTypingIndicator(phoneNumber);
        
        try {
            // Simulate typing delay (realistic feel)
            Thread.sleep(1000 + (message.length() * 10)); // Roughly 10ms per character
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        stopTypingIndicator(phoneNumber);
        return sendMessage(phoneNumber, message);
    }
}
