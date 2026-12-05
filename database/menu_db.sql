-- Script Database cho Menu Service (MySQL)
-- De tai: Quan ly quan nuoc / Cafe / Tra sua
-- Cac bang: categories, menu_items

CREATE DATABASE IF NOT EXISTS menu_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE menu_db;

-- 1. Bang danh muc do uong (categories)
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
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    stock_quantity INT DEFAULT 50,
    order_count INT DEFAULT 0,
    image_url VARCHAR(255),
    category_id BIGINT,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

-- Du lieu mau (5 danh muc, 8 mon nuoc)
INSERT INTO categories (name, description) VALUES
('Cà phê', 'Cà phê pha phin truyền thống và pha máy'),
('Trà sữa', 'Các món trà sữa đậm vị trà kèm topping'),
('Trà trái cây', 'Trà hoa quả nhiệt đới tươi mát giải nhiệt'),
('Đá xay & Matcha', 'Các món đá xay và trà xanh Nhật Bản'),
('Topping', 'Trân châu, thạch, pudding');

INSERT INTO menu_items (name, description, price, is_available, stock_quantity, order_count, image_url, category_id) VALUES
('Cà phê muối', 'Cà phê nguyên chất kết hợp lớp kem muối béo ngậy', 35000, true, 50, 0, 'https://example.com/cf-muoi.jpg', 1),
('Bạc xỉu đá', 'Sữa tươi béo ngậy hòa quyện cùng cà phê phin', 32000, true, 50, 0, 'https://example.com/bac-xiu.jpg', 1),
('Trà sữa Oolong nướng', 'Trà sữa đậm vị thơm ngậy sốt nướng', 45000, true, 50, 0, 'https://example.com/ts-oolong.jpg', 2),
('Hồng trà sữa trân châu', 'Hồng trà thơm đậm kết hợp trân châu đường đen', 42000, true, 50, 0, 'https://example.com/hong-tra-sua.jpg', 2),
('Trà đào cam sả', 'Trà đào thanh ngọt kết hợp sả và cam vàng', 40000, true, 50, 0, 'https://example.com/tra-dao.jpg', 3),
('Trà vải hoa hồng', 'Trà ô long thanh mát kết hợp vải thiều ngọt dịu', 42000, true, 50, 0, 'https://example.com/tra-vai.jpg', 3),
('Matcha Latte đá xay', 'Bột trà xanh Uji kết hợp sữa tươi và kem cheese', 48000, true, 50, 0, 'https://example.com/matcha-latte.jpg', 4),
('Trân châu đen đường đen', 'Topping trân châu dẻo dai', 10000, true, 50, 0, 'https://example.com/tran-chau.jpg', 5);
