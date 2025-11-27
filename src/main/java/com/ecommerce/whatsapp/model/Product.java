package com.ecommerce.whatsapp.model;

import com.pgvector.PGvector;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String brand;

    private String processor;

    @Column(name = "ram_gb")
    private Integer ramGb;

    @Column(name = "storage_gb")
    private Integer storageGb;

    @Column(name = "storage_type")
    private String storageType;

    private String gpu;

    @Column(name = "screen_size")
    private BigDecimal screenSize;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "in_stock")
    private Boolean inStock = true;

    private BigDecimal rating;

    @Column(columnDefinition = "vector(384)")
    private PGvector embedding;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Helper method to convert float array to PGvector
    public void setEmbeddingFromArray(float[] vector) {
        this.embedding = new PGvector(vector);
    }

    // Helper method to get embedding as float array
    public float[] getEmbeddingAsArray() {
        if (embedding == null) return null;
        return embedding.toArray();
    }

    // Helper method to create a product summary for RAG context
    public String toContextString() {
        return String.format(
            "%s by %s - Processor: %s, RAM: %dGB, Storage: %dGB %s, GPU: %s, " +
            "Screen: %.1f\", Price: $%.2f, Rating: %.1f/5, Description: %s",
            name, brand, processor, ramGb, storageGb, storageType, gpu,
            screenSize, price, rating, description
        );
    }

    // Simplified display format for WhatsApp messages
    public String toWhatsAppFormat() {
        StringBuilder sb = new StringBuilder();
        sb.append("🔹 *").append(name).append("*\n");
        sb.append("💻 Brand: ").append(brand).append("\n");
        sb.append("⚡ Processor: ").append(processor).append("\n");
        sb.append("🧠 RAM: ").append(ramGb).append("GB\n");
        sb.append("💾 Storage: ").append(storageGb).append("GB ").append(storageType).append("\n");
        if (gpu != null && !gpu.isEmpty()) {
            sb.append("🎮 GPU: ").append(gpu).append("\n");
        }
        sb.append("📐 Screen: ").append(screenSize).append("\"\n");
        sb.append("💵 Price: $").append(price).append("\n");
        sb.append("⭐ Rating: ").append(rating).append("/5\n");
        return sb.toString();
    }
}
