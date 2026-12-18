-- Script Database cho Menu Service (MySQL)
-- De tai: Quan ly Quan Cafe / Tra sua Moc Lam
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

-- Du lieu mau (7 danh muc, 20 mon nuoc & banh ngot kem anh that)
INSERT INTO categories (name, description) VALUES
('Cà phê', 'Cà phê pha phin truyền thống và pha máy'),
('Trà sữa', 'Các món trà sữa đậm vị trà kèm topping'),
('Trà trái cây', 'Trà hoa quả nhiệt đới tươi mát giải nhiệt'),
('Topping', 'Trân châu, thạch, pudding'),
('Đá xay & Sinh tố', 'Các món đá xay mát lạnh và sinh tố trái cây tươi'),
('Nước ép tươi', 'Nước ép trái cây nguyên chất giàu vitamin'),
('Bánh ngọt', 'Bánh ngọt thủ công ăn kèm cà phê và trà');

INSERT INTO menu_items (name, description, price, is_available, stock_quantity, order_count, image_url, category_id) VALUES
('Cà phê muối', 'Cà phê nguyên chất kết hợp lớp kem muối béo ngậy', 35000, true, 50, 0, '/images/menu/caphe_muoi.jpg', 1),
('Cà phê đen đá', 'Cà phê phin đậm đà hương vị truyền thống Việt Nam', 25000, true, 50, 0, '/images/menu/caphe_denda.jpg', 1),
('Cà phê sữa đá', 'Cà phê rang mộc hòa quyện sữa đặc thơm béo', 29000, true, 50, 0, '/images/menu/caphe_suada.jpg', 1),
('Bạc xỉu đá', 'Sữa tươi béo ngậy hòa quyện cùng cà phê phin', 32000, true, 50, 0, '/images/menu/bac_xiu.jpg', 1),
('Cà phê cốt dừa', 'Cà phê đậm vị xay cùng cốt dừa béo thơm mát lạnh', 39000, true, 50, 0, '/images/menu/caphe_cotdua.jpg', 1),
('Cappuccino nóng', 'Espresso chuẩn Ý phủ bọt sữa mịn màng nghệ thuật', 45000, true, 50, 0, '/images/menu/cappuccino.jpg', 1),
('Trà sữa Oolong nướng', 'Trà sữa đậm vị thơm ngậy sốt nướng', 45000, true, 50, 0, '/images/menu/trasua_olong.jpg', 2),
('Hồng trà sữa trân châu', 'Hồng trà thơm đậm kết hợp trân châu đường đen', 42000, true, 50, 0, '/images/menu/trasua_tranchau.jpg', 2),
('Trà sữa Matcha đậu đỏ', 'Matcha Nhật Bản hòa quyện sữa tươi và đậu đỏ bùi ngọt', 46000, true, 50, 0, '/images/menu/trasua_matcha.jpg', 2),
('Trà đào cam sả', 'Trà đào thanh ngọt kết hợp sả và cam vàng', 40000, true, 50, 0, '/images/menu/tradao_camsa.jpg', 3),
('Trà đào thanh mát', 'Trà đen ủ lạnh kèm miếng đào vàng giòn ngọt', 38000, true, 50, 0, '/images/menu/tra_dao.jpg', 3),
('Trà vải hoa hồng', 'Trà ô long thanh mát kết hợp vải thiều ngọt dịu', 42000, true, 50, 0, '/images/menu/tra_vai.jpg', 3),
('Matcha Latte đá xay', 'Bột trà xanh Uji kết hợp sữa tươi và kem cheese', 48000, true, 50, 0, '/images/menu/matcha_daxay.jpg', 5),
('Sinh tố bơ sáp Đắk Lắk', 'Bơ sáp dẻo mịn xay cùng sữa tươi thơm béo', 49000, true, 50, 0, '/images/menu/sinhto_bo.jpg', 5),
('Nước cam ép nguyên chất', 'Cam vàng tươi vắt nguyên chất thanh mát giải nhiệt', 38000, true, 50, 0, '/images/menu/nuoc_cam.jpg', 6),
('Tiramisu cacao', 'Bánh Tiramisu mềm mịn phủ bột cacao đậm đà', 45000, true, 50, 0, '/images/menu/tiramisu.jpg', 7),
('Cheesecake dâu tây', 'Bánh phô mai nướng béo nhẹ dùng kèm sốt dâu tươi', 48000, true, 50, 0, '/images/menu/cheesecake.jpg', 7),
('Bánh sừng bò Croissant bơ Pháp', 'Croissant vỏ giòn rụm nhiều lớp thơm lừng bơ lạt', 35000, true, 50, 0, '/images/menu/croissant.jpg', 7),
('Mousse chanh dây', 'Lớp mousse chua ngọt thanh mát cân bằng vị béo', 42000, true, 50, 0, '/images/menu/mousse_chanhday.jpg', 7),
('Trân châu đen đường đen', 'Topping trân châu dẻo dai nấu đường đen', 10000, true, 50, 0, '/images/menu/trasua_tranchau.jpg', 4);
