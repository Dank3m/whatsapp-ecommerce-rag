package com.ecommerce.whatsapp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductSpecs {
    
    private String brand;
    private String processor;
    
    @JsonProperty("min_ram_gb")
    private Integer minRamGb;
    
    @JsonProperty("min_storage_gb")
    private Integer minStorageGb;
    
    @JsonProperty("storage_type")
    private String storageType; // SSD or HDD
    
    private String gpu;
    
    @JsonProperty("min_screen_size")
    private BigDecimal minScreenSize;
    
    @JsonProperty("max_price")
    private BigDecimal maxPrice;
    
    @JsonProperty("min_price")
    private BigDecimal minPrice;
    
    private String purpose; // gaming, business, student, etc.
    
    @JsonProperty("min_rating")
    private BigDecimal minRating;

    // Helper methods
    public boolean hasAnySpecs() {
        return brand != null || processor != null || minRamGb != null || 
               minStorageGb != null || gpu != null || maxPrice != null || 
               purpose != null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Specifications: ");
        if (brand != null) sb.append("Brand: ").append(brand).append(", ");
        if (processor != null) sb.append("Processor: ").append(processor).append(", ");
        if (minRamGb != null) sb.append("RAM: ").append(minRamGb).append("GB+, ");
        if (minStorageGb != null) sb.append("Storage: ").append(minStorageGb).append("GB+, ");
        if (storageType != null) sb.append("Storage Type: ").append(storageType).append(", ");
        if (gpu != null) sb.append("GPU: ").append(gpu).append(", ");
        if (maxPrice != null) sb.append("Max Price: $").append(maxPrice).append(", ");
        if (purpose != null) sb.append("Purpose: ").append(purpose);
        return sb.toString();
    }
}
