package com.ecommerce.whatsapp.service;

import com.ecommerce.whatsapp.dto.ProductSpecs;
import com.ecommerce.whatsapp.model.Conversation;
import com.ecommerce.whatsapp.model.Product;
import com.ecommerce.whatsapp.repository.ConversationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RAGService {

    @Autowired
    private GroqService groqService;

    @Autowired
    private ProductService productService;

    @Autowired
    private ConversationRepository conversationRepository;

    /**
     * Main method to handle user query and generate response
     */
    public String handleQuery(String userMessage, String phoneNumber) {
        log.info("Processing query from {}: {}", phoneNumber, userMessage);

        try {
            // Check if it's a greeting
            if (groqService.isGreeting(userMessage)) {
                String response = groqService.generateGreeting(null);
                saveConversation(phoneNumber, userMessage, response);
                return response;
            }

            // Step 1: Extract product specifications from user query
            ProductSpecs specs = groqService.extractSpecs(userMessage);
            log.debug("Extracted specs: {}", specs);

            // Step 2: Search for matching products using vector similarity + filters
            List<Product> matchingProducts = productService.searchProducts(userMessage, specs);
            log.info("Found {} matching products", matchingProducts.size());

            // Step 3: Build context from products
            String productContext = productService.buildProductContext(matchingProducts);

            // Step 4: Get conversation history for context
            String conversationHistory = getConversationHistory(phoneNumber, 3);

            // Step 5: Generate response using LLM with RAG
            String response = groqService.generateResponse(
                userMessage, 
                productContext, 
                conversationHistory
            );

            // Step 6: Save conversation
            saveConversation(phoneNumber, userMessage, response);

            log.info("Generated response for {}", phoneNumber);
            return response;

        } catch (Exception e) {
            log.error("Error processing query: {}", e.getMessage(), e);
            String errorResponse = "Oops! Something went wrong on my end. 😅 " +
                                  "Could you try asking again? I'm here to help!";
            saveConversation(phoneNumber, userMessage, errorResponse);
            return errorResponse;
        }
    }

    /**
     * Handle product recommendation with detailed formatting
     */
    public String handleProductRecommendation(String userMessage, String phoneNumber) {
        try {
            // Extract specs
            ProductSpecs specs = groqService.extractSpecs(userMessage);
            
            // Search products
            List<Product> products = productService.searchProducts(userMessage, specs);
            
            // Generate natural language response
            String productContext = productService.buildProductContext(products);
            String conversationHistory = getConversationHistory(phoneNumber, 3);
            
            String response = groqService.generateResponse(
                userMessage, 
                productContext, 
                conversationHistory
            );
            
            // Save conversation
            saveConversation(phoneNumber, userMessage, response);
            
            return response;
            
        } catch (Exception e) {
            log.error("Error in product recommendation: {}", e.getMessage(), e);
            return "I'm having trouble finding products right now. Please try again! 💻";
        }
    }

    /**
     * Get conversation history for context
     */
    private String getConversationHistory(String phoneNumber, int limit) {
        List<Conversation> recentConversations = conversationRepository
            .findTop10ByPhoneNumberOrderByCreatedAtDesc(phoneNumber);

        if (recentConversations.isEmpty()) {
            return "No previous conversation";
        }

        // Take only the most recent 'limit' conversations
        List<Conversation> limitedConversations = recentConversations.stream()
            .limit(limit)
            .collect(Collectors.toList());

        StringBuilder history = new StringBuilder();
        for (Conversation conv : limitedConversations) {
            history.append("User: ").append(conv.getUserMessage()).append("\n");
            history.append("Assistant: ").append(conv.getBotResponse()).append("\n");
        }

        return history.toString();
    }

    /**
     * Save conversation to database
     */
    private void saveConversation(String phoneNumber, String userMessage, String botResponse) {
        try {
            String sessionId = generateSessionId(phoneNumber);
            Conversation conversation = new Conversation(
                phoneNumber, 
                userMessage, 
                botResponse, 
                sessionId
            );
            conversationRepository.save(conversation);
            log.debug("Saved conversation for {}", phoneNumber);
        } catch (Exception e) {
            log.error("Error saving conversation: {}", e.getMessage(), e);
        }
    }

    /**
     * Generate session ID (can be enhanced with actual session management)
     */
    private String generateSessionId(String phoneNumber) {
        // Simple session ID based on phone and date
        // In production, implement proper session management
        return phoneNumber + "_" + System.currentTimeMillis() / (1000 * 60 * 60); // Hour-based session
    }

    /**
     * Handle follow-up questions
     */
    public String handleFollowUp(String userMessage, String phoneNumber) {
        // Get recent context
        String history = getConversationHistory(phoneNumber, 5);
        
        // If asking about specific product details
        if (userMessage.toLowerCase().contains("more details") || 
            userMessage.toLowerCase().contains("tell me more")) {
            
            // Get the products from last query
            List<Product> recentProducts = productService.getAllInStockProducts();
            String context = productService.buildProductContext(
                recentProducts.stream().limit(3).collect(Collectors.toList())
            );
            
            String response = groqService.generateResponse(userMessage, context, history);
            saveConversation(phoneNumber, userMessage, response);
            return response;
        }
        
        // General follow-up
        return handleQuery(userMessage, phoneNumber);
    }

    /**
     * Clear conversation history for a user
     */
    public void clearHistory(String phoneNumber) {
        // In a production system, you might want to archive instead of delete
        List<Conversation> conversations = conversationRepository
            .findByPhoneNumberOrderByCreatedAtDesc(phoneNumber);
        conversationRepository.deleteAll(conversations);
        log.info("Cleared conversation history for {}", phoneNumber);
    }
}
