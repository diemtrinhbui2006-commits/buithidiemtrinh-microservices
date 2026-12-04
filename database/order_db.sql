-- Script Database cho Order Service (SQL Server)
-- De tai: Quan ly quan nuoc / Cafe / Tra sua
-- Cac bang: tables, orders, order_items

IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'order_db')
BEGIN
    CREATE DATABASE order_db;
END
GO

USE order_db;
GO

-- 1. Bang ban (tables)
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='tables' and xtype='U')
BEGIN
    CREATE TABLE tables (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        table_number INT NOT NULL UNIQUE,
        name NVARCHAR(50),
        capacity INT DEFAULT 4,
        status VARCHAR(30) DEFAULT 'EMPTY',
        location NVARCHAR(100)
    );
END
GO

-- 2. Bang phieu goi mon (orders)
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='orders' and xtype='U')
BEGIN
    CREATE TABLE orders (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        order_code VARCHAR(50) NOT NULL UNIQUE,
        customer_name NVARCHAR(100),
        customer_phone VARCHAR(20),
        table_number INT,
        order_type VARCHAR(20) DEFAULT 'DINE_IN',
        total_amount DECIMAL(12, 2) NOT NULL,
        status VARCHAR(30) DEFAULT 'PENDING',
        created_at DATETIME2 DEFAULT GETDATE()
    );
END
GO

-- 3. Bang chi tiet mon goi (order_items)
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='order_items' and xtype='U')
BEGIN
    CREATE TABLE order_items (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        order_id BIGINT NOT NULL,
        product_id BIGINT NOT NULL,
        product_name NVARCHAR(150) NOT NULL,
        unit_price DECIMAL(12, 2) NOT NULL,
        quantity INT NOT NULL,
        size VARCHAR(10) DEFAULT 'M',
        sugar_level VARCHAR(10) DEFAULT '100%',
        ice_level VARCHAR(10) DEFAULT '100%',
        topping_notes NVARCHAR(255),
        subtotal DECIMAL(12, 2) NOT NULL,
        CONSTRAINT FK_Order_Items FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
    );
END
GO

-- Du lieu mau (5 ban)
IF NOT EXISTS (SELECT 1 FROM tables)
BEGIN
    INSERT INTO tables (table_number, name, capacity, status, location) VALUES
    (1, N'Bàn 1', 4, 'EMPTY', N'Tầng 1'),
    (2, N'Bàn 2', 2, 'OCCUPIED', N'Tầng 1'),
    (3, N'Bàn 3', 6, 'EMPTY', N'Sân vườn'),
    (4, N'Bàn 4', 4, 'RESERVED', N'Phòng lạnh'),
    (5, N'Bàn 5', 4, 'OCCUPIED', N'Tầng 1');
END
GO
