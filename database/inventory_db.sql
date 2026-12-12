-- Script Database cho Inventory Service (MySQL)
-- De tai: Quan ly quan nuoc / Cafe / Tra sua
-- Cac bang: ingredients, inventory_transactions

CREATE DATABASE IF NOT EXISTS inventory_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE inventory_db;

CREATE TABLE IF NOT EXISTS ingredients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    unit VARCHAR(30) NOT NULL,
    current_stock DECIMAL(12, 2) NOT NULL DEFAULT 0,
    min_threshold DECIMAL(12, 2) NOT NULL DEFAULT 0,
    unit_cost DECIMAL(12, 2) NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS inventory_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ingredient_id BIGINT NOT NULL,
    transaction_type VARCHAR(30) NOT NULL,
    quantity DECIMAL(12, 2) NOT NULL,
    reference_code VARCHAR(60),
    note VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ingredient_id) REFERENCES ingredients(id) ON DELETE CASCADE
);

INSERT INTO ingredients (code, name, unit, current_stock, min_threshold, unit_cost, active) VALUES
('ING-COFFEE', 'Hạt cà phê Arabica rang mộc', 'g', 5000.00, 1000.00, 350.00, true),
('ING-TEA', 'Trà Oolong nướng nguyên lá', 'g', 3000.00, 500.00, 420.00, true),
('ING-MILK', 'Sữa tươi thanh trùng', 'ml', 12000.00, 2000.00, 38.00, true),
('ING-PEARL', 'Trân châu đen đường đen', 'g', 4000.00, 800.00, 95.00, true),
('ING-SYRUP', 'Syrup đào & cam sả', 'ml', 2500.00, 500.00, 120.00, true),
('ING-CUP', 'Ly nhựa PP 500ml kèm nắp', 'ly', 500.00, 100.00, 900.00, true);
