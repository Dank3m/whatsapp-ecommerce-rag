package com.ecommerce.whatsapp.repository;

import com.ecommerce.whatsapp.model.Product;
import com.pgvector.PGvector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Vector similarity search with filters
    @Query(value = """
        SELECT * FROM products 
        WHERE in_stock = true
        AND (:brand IS NULL OR LOWER(brand) = LOWER(:brand))
        AND (:minRam IS NULL OR ram_gb >= :minRam)
        AND (:minStorage IS NULL OR storage_gb >= :minStorage)
        AND (:storageType IS NULL OR LOWER(storage_type) = LOWER(:storageType))
        AND (:maxPrice IS NULL OR price <= :maxPrice)
        AND (:minPrice IS NULL OR price >= :minPrice)
        AND (:minRating IS NULL OR rating >= :minRating)
        AND embedding IS NOT NULL
        ORDER BY embedding <=> CAST(:queryEmbedding AS vector)
        LIMIT :limit
        """, nativeQuery = true)
    List<Product> findBySimilarityAndFilters(
        @Param("queryEmbedding") String queryEmbedding,
        @Param("brand") String brand,
        @Param("minRam") Integer minRam,
        @Param("minStorage") Integer minStorage,
        @Param("storageType") String storageType,
        @Param("maxPrice") BigDecimal maxPrice,
        @Param("minPrice") BigDecimal minPrice,
        @Param("minRating") BigDecimal minRating,
        @Param("limit") int limit
    );

    // Simple vector similarity search without filters
    @Query(value = """
        SELECT * FROM products 
        WHERE in_stock = true
        AND embedding IS NOT NULL
        ORDER BY embedding <=> CAST(:queryEmbedding AS vector)
        LIMIT :limit
        """, nativeQuery = true)
    List<Product> findBySimilarity(
        @Param("queryEmbedding") String queryEmbedding,
        @Param("limit") int limit
    );

    // Find by brand
    List<Product> findByBrandIgnoreCaseAndInStockTrue(String brand);

    // Find by price range
    List<Product> findByPriceBetweenAndInStockTrueOrderByPriceAsc(
        BigDecimal minPrice, BigDecimal maxPrice
    );

    // Find by RAM
    List<Product> findByRamGbGreaterThanEqualAndInStockTrueOrderByPriceAsc(Integer ramGb);

    // Find products without embeddings (for batch embedding generation)
    List<Product> findByEmbeddingIsNull();

    // Find all in-stock products
    List<Product> findByInStockTrueOrderByRatingDesc();
}
