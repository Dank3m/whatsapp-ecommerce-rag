package com.ecommerce.whatsapp.service;

import com.ecommerce.whatsapp.dto.ProductSpecs;
import com.ecommerce.whatsapp.model.Product;
import com.ecommerce.whatsapp.repository.ProductRepository;
import com.pgvector.PGvector;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private EmbeddingService embeddingService;

    @Value("${rag.max.products.return:5}")
    private int maxProductsReturn;

    /**
     * Search products using vector similarity and filters
     */
    public List<Product> searchProducts(String query, ProductSpecs specs) {
        log.info("Searching products with query: {} and specs: {}", query, specs);

        // Generate embedding for the query
        float[] queryEmbedding = embeddingService.generateEmbedding(query);
        String embeddingString = vectorToString(queryEmbedding);

        // Search with filters if specs are provided
        if (specs != null && specs.hasAnySpecs()) {
            return productRepository.findBySimilarityAndFilters(
                embeddingString,
                specs.getBrand(),
                specs.getMinRamGb(),
                specs.getMinStorageGb(),
                specs.getStorageType(),
                specs.getMaxPrice(),
                specs.getMinPrice(),
                specs.getMinRating(),
                maxProductsReturn
            );
        } else {
            // Simple similarity search without filters
            return productRepository.findBySimilarity(embeddingString, maxProductsReturn);
        }
    }

    /**
     * Get all products in stock
     */
    public List<Product> getAllInStockProducts() {
        return productRepository.findByInStockTrueOrderByRatingDesc();
    }

    /**
     * Get product by ID
     */
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    /**
     * Generate and save embeddings for all products without embeddings
     */
    @Transactional
    public void generateMissingEmbeddings() {
        List<Product> productsWithoutEmbeddings = productRepository.findByEmbeddingIsNull();
        
        log.info("Generating embeddings for {} products", productsWithoutEmbeddings.size());
        
        for (Product product : productsWithoutEmbeddings) {
            try {
                String embeddingText = embeddingService.createProductEmbeddingText(
                    product.getName(),
                    product.getBrand(),
                    product.getProcessor(),
                    product.getRamGb() != null ? product.getRamGb().toString() : null,
                    product.getStorageGb() != null ? product.getStorageGb().toString() : null,
                    product.getGpu(),
                    product.getDescription()
                );
                
                float[] embedding = embeddingService.generateEmbedding(embeddingText);
                product.setEmbedding(new PGvector(embedding));
                productRepository.save(product);
                
                log.debug("Generated embedding for product: {}", product.getName());
                
                // Add small delay to avoid rate limiting
                Thread.sleep(100);
                
            } catch (Exception e) {
                log.error("Error generating embedding for product {}: {}", 
                    product.getId(), e.getMessage());
            }
        }
        
        log.info("Finished generating embeddings");
    }

    /**
     * Build context string from products for RAG
     */
    public String buildProductContext(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return "No products match your criteria. We have a wide range of laptops available. " +
                   "Could you adjust your requirements or ask for general recommendations?";
        }

        StringBuilder context = new StringBuilder();
        context.append(String.format("Found %d matching products:\n\n", products.size()));
        
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            context.append(String.format("%d. %s\n", i + 1, p.toContextString()));
        }
        
        return context.toString();
    }

    /**
     * Format products for WhatsApp display
     */
    public String formatProductsForWhatsApp(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return "😔 Sorry, I couldn't find any laptops matching your criteria.\n\n" +
                   "Try adjusting your requirements or ask me for general recommendations!";
        }

        StringBuilder message = new StringBuilder();
        message.append("Here are my top recommendations:\n\n");
        
        for (int i = 0; i < Math.min(products.size(), 3); i++) {
            Product p = products.get(i);
            message.append(p.toWhatsAppFormat());
            if (i < Math.min(products.size(), 3) - 1) {
                message.append("\n---\n\n");
            }
        }
        
        if (products.size() > 3) {
            message.append(String.format("\n\n_And %d more options available!_", products.size() - 3));
        }
        
        message.append("\n\nWant more details on any of these? Just ask! 😊");
        
        return message.toString();
    }

    /**
     * Convert float array to PostgreSQL vector string format
     */
    private String vectorToString(float[] vector) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < vector.length; i++) {
            sb.append(vector[i]);
            if (i < vector.length - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Save a new product
     */
    @Transactional
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    /**
     * Delete a product
     */
    @Transactional
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
