-- Database Initialization Script for WhatsApp Ecommerce RAG

-- Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Drop existing tables if they exist (for clean setup)
DROP TABLE IF EXISTS conversations CASCADE;
DROP TABLE IF EXISTS products CASCADE;

-- Products table with vector embeddings
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    brand VARCHAR(100) NOT NULL,
    processor VARCHAR(100),
    ram_gb INTEGER,
    storage_gb INTEGER,
    storage_type VARCHAR(20), -- SSD or HDD
    gpu VARCHAR(100),
    screen_size DECIMAL(3,1),
    price DECIMAL(10,2) NOT NULL,
    description TEXT,
    image_url TEXT,
    in_stock BOOLEAN DEFAULT true,
    rating DECIMAL(2,1),
    embedding vector(384), -- 384 dimensions for all-MiniLM-L6-v2
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create index for fast vector similarity search
CREATE INDEX ON products USING ivfflat (embedding vector_cosine_ops) WITH (lists = 100);

-- Create indexes for common filter queries
CREATE INDEX idx_products_brand ON products(brand);
CREATE INDEX idx_products_price ON products(price);
CREATE INDEX idx_products_ram ON products(ram_gb);
CREATE INDEX idx_products_storage ON products(storage_gb);
CREATE INDEX idx_products_in_stock ON products(in_stock);

-- Conversations table for storing chat history
CREATE TABLE conversations (
    id BIGSERIAL PRIMARY KEY,
    phone_number VARCHAR(20) NOT NULL,
    user_message TEXT NOT NULL,
    bot_response TEXT,
    session_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_conversations_phone ON conversations(phone_number);
CREATE INDEX idx_conversations_session ON conversations(session_id);
CREATE INDEX idx_conversations_created_at ON conversations(created_at DESC);

-- Sample data insertion
INSERT INTO products (name, brand, processor, ram_gb, storage_gb, storage_type, gpu, screen_size, price, description, in_stock, rating) VALUES
('ThinkPad X1 Carbon Gen 11', 'Lenovo', 'Intel Core i7-1365U', 16, 512, 'SSD', 'Intel Iris Xe', 14.0, 1499.99, 'Ultralight business laptop with exceptional battery life and premium build quality', true, 4.7),
('MacBook Air M2', 'Apple', 'Apple M2', 16, 512, 'SSD', 'Apple M2 GPU', 13.6, 1399.99, 'Thin and light laptop with amazing performance and battery life, perfect for everyday use', true, 4.8),
('Dell XPS 13 Plus', 'Dell', 'Intel Core i7-1360P', 16, 512, 'SSD', 'Intel Iris Xe', 13.4, 1299.99, 'Premium ultrabook with stunning InfinityEdge display and modern design', true, 4.6),
('HP Pavilion Gaming 15', 'HP', 'AMD Ryzen 7 5800H', 16, 512, 'SSD', 'NVIDIA RTX 3050', 15.6, 899.99, 'Budget gaming laptop with good performance for 1080p gaming', true, 4.3),
('ASUS ROG Zephyrus G14', 'ASUS', 'AMD Ryzen 9 6900HS', 32, 1000, 'SSD', 'NVIDIA RTX 3060', 14.0, 1649.99, 'Powerful compact gaming laptop with excellent performance and portability', true, 4.7),
('Acer Aspire 5', 'Acer', 'Intel Core i5-1235U', 8, 512, 'SSD', 'Intel Iris Xe', 15.6, 549.99, 'Affordable everyday laptop for students and basic productivity tasks', true, 4.2),
('MacBook Pro 16 M3 Pro', 'Apple', 'Apple M3 Pro', 36, 1000, 'SSD', 'Apple M3 Pro GPU', 16.2, 2899.99, 'Professional powerhouse for video editing, 3D rendering, and intensive creative work', true, 4.9),
('Lenovo IdeaPad 3', 'Lenovo', 'AMD Ryzen 5 5500U', 8, 256, 'SSD', 'AMD Radeon', 15.6, 449.99, 'Budget-friendly laptop for everyday computing and online learning', true, 4.0),
('MSI Katana GF66', 'MSI', 'Intel Core i7-12650H', 16, 512, 'SSD', 'NVIDIA RTX 3060', 15.6, 1199.99, 'Mid-range gaming laptop with solid performance for modern games', true, 4.4),
('Microsoft Surface Laptop 5', 'Microsoft', 'Intel Core i7-1255U', 16, 512, 'SSD', 'Intel Iris Xe', 13.5, 1299.99, 'Elegant laptop with amazing touchscreen and premium build', true, 4.5),
('ASUS VivoBook 15', 'ASUS', 'Intel Core i3-1115G4', 8, 256, 'SSD', 'Intel UHD', 15.6, 399.99, 'Entry-level laptop perfect for basic tasks and students', true, 3.9),
('Razer Blade 15', 'Razer', 'Intel Core i9-13900H', 32, 1000, 'SSD', 'NVIDIA RTX 4070', 15.6, 2799.99, 'Premium gaming laptop with desktop-class performance and RGB lighting', true, 4.8),
('Dell Inspiron 15', 'Dell', 'Intel Core i5-1235U', 8, 512, 'SSD', 'Intel Iris Xe', 15.6, 599.99, 'Reliable laptop for work and entertainment at home', true, 4.1),
('HP Envy x360', 'HP', 'AMD Ryzen 7 5825U', 16, 512, 'SSD', 'AMD Radeon', 15.6, 849.99, 'Versatile 2-in-1 convertible laptop with touchscreen', true, 4.4),
('Acer Predator Helios 300', 'Acer', 'Intel Core i7-12700H', 16, 512, 'SSD', 'NVIDIA RTX 3070 Ti', 15.6, 1499.99, 'High-performance gaming laptop with excellent cooling', true, 4.6);

-- Function to calculate cosine similarity (helper for queries)
CREATE OR REPLACE FUNCTION cosine_similarity(a vector, b vector)
RETURNS float AS $$
BEGIN
    RETURN 1 - (a <=> b);
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- View for product search with all details
CREATE OR REPLACE VIEW product_details AS
SELECT 
    id,
    name,
    brand,
    processor,
    ram_gb,
    storage_gb,
    storage_type,
    gpu,
    screen_size,
    price,
    description,
    in_stock,
    rating,
    embedding
FROM products
WHERE in_stock = true;

COMMENT ON TABLE products IS 'Stores laptop products with vector embeddings for semantic search';
COMMENT ON TABLE conversations IS 'Stores WhatsApp conversation history for context and analytics';
