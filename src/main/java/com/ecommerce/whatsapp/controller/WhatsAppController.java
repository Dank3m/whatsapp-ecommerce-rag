package com.ecommerce.whatsapp.controller;

import com.ecommerce.whatsapp.dto.WhatsAppWebhook;
import com.ecommerce.whatsapp.service.RAGService;
import com.ecommerce.whatsapp.service.WhatsAppService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/webhook")
@Slf4j
public class WhatsAppController {

    @Autowired
    private RAGService ragService;

    @Autowired
    private WhatsAppService whatsAppService;

    /**
     * Main webhook endpoint for WhatsApp messages
     */
    @PostMapping("/whatsapp")
    public ResponseEntity<String> handleWhatsAppWebhook(@RequestBody WhatsAppWebhook webhook) {
        
        log.info("Received webhook event: {}", webhook.getEvent());

        // Only process message events
        if (!"message".equals(webhook.getEvent())) {
            return ResponseEntity.ok("Event ignored");
        }

        WhatsAppWebhook.PayloadData payload = webhook.getPayload();
        
        // Ignore messages sent by the bot itself
        if (payload.getFromMe() != null && payload.getFromMe()) {
            return ResponseEntity.ok("Own message ignored");
        }

        // Only process text messages
        if (!"chat".equals(payload.getType()) && !"text".equals(payload.getType())) {
            log.debug("Non-text message type ignored: {}", payload.getType());
            return ResponseEntity.ok("Non-text message ignored");
        }

        // Process message asynchronously
        processMessageAsync(payload.getFrom(), payload.getBody());

        return ResponseEntity.ok("Message received");
    }

    /**
     * Process message asynchronously to avoid blocking the webhook
     */
    @Async
    public void processMessageAsync(String phoneNumber, String message) {
        try {
            log.info("Processing message from {}: {}", phoneNumber, message);

            // Send typing indicator
            whatsAppService.sendTypingIndicator(phoneNumber);

            // Process with RAG service
            String response = ragService.handleQuery(message, phoneNumber);

            // Stop typing and send response
            whatsAppService.stopTypingIndicator(phoneNumber);
            whatsAppService.sendMessage(phoneNumber, response);

        } catch (Exception e) {
            log.error("Error processing message from {}: {}", phoneNumber, e.getMessage(), e);
            
            // Send error message to user
            whatsAppService.sendMessage(
                phoneNumber, 
                "Sorry, I encountered an error processing your message. Please try again! 😊"
            );
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        boolean sessionActive = whatsAppService.isSessionActive();
        
        if (sessionActive) {
            return ResponseEntity.ok("WhatsApp session is active");
        } else {
            return ResponseEntity.status(503).body("WhatsApp session is not active");
        }
    }

    /**
     * Test endpoint to send a message (for debugging)
     */
    @PostMapping("/test-send")
    public ResponseEntity<String> testSend(
            @RequestParam String phoneNumber,
            @RequestParam String message) {
        
        boolean sent = whatsAppService.sendMessage(phoneNumber, message);
        
        if (sent) {
            return ResponseEntity.ok("Message sent successfully");
        } else {
            return ResponseEntity.status(500).body("Failed to send message");
        }
    }
}
