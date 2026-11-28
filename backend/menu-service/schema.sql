-- Script Database cho Menu Service (MySQL)
-- De tai: Quan ly quan nuoc / Cafe / Tra sua
-- Cac bang: categories, menu_items

CREATE DATABASE IF NOT EXISTS menu_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE menu_db;

-- 1. Bang loai san pham (categories)
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT
);

-- 2. Bang mon thuc don (menu_items)
CREATE TABLE IF NOT EXISTS menu_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    price DECIMAL(12, 2) NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    image_url VARCHAR(255),
    category_id BIGINT,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

-- Du lieu mau
INSERT INTO categories (name, description) VALUES
('Cà phê', 'Cà phê pha phin truyền thống và pha máy'),
('Trà sữa', 'Các món trà sữa đậm vị trà kèm topping'),
('Trà trái cây', 'Trà hoa quả nhiệt đới tươi mát giải nhiệt'),
('Topping', 'Trân châu, thạch, pudding');

INSERT INTO menu_items (name, description, price, is_available, image_url, category_id) VALUES
('Cà phê muối', 'Cà phê nguyên chất kết hợp lớp kem muối béo ngậy', 35000, true, 'https://example.com/cf-muoi.jpg', 1),
('Trà sữa Oolong nướng', 'Trà sữa đậm vị thơm ngậy sốt nướng', 45000, true, 'https://example.com/ts-oolong.jpg', 2),
('Trà đào cam sả', 'Trà đào thanh ngọt kết hợp sả và cam vàng', 40000, true, 'https://example.com/tra-dao.jpg', 3),
('Trân châu đen đường đen', 'Topping trân châu dẻo dai', 10000, true, 'https://example.com/tran-chau.jpg', 4);
