-- Script Database cho Payment Service (SQL Server)
-- De tai: Quan ly quan nuoc / Cafe / Tra sua
-- Bang: payments

IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'payment_db')
BEGIN
    CREATE DATABASE payment_db;
END
GO

USE payment_db;
GO

IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='payments' and xtype='U')
BEGIN
    CREATE TABLE payments (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        payment_code VARCHAR(50) NOT NULL UNIQUE,
        order_id BIGINT NOT NULL,
        order_code VARCHAR(50) NOT NULL UNIQUE,
        amount DECIMAL(12, 2) NOT NULL,
        subtotal DECIMAL(12, 2) NULL,
        discount DECIMAL(12, 2) DEFAULT 0,
        promotion_code VARCHAR(40) NULL,
        customer_id BIGINT NULL,
        payment_method VARCHAR(30) NOT NULL DEFAULT 'CASH',
        status VARCHAR(30) NOT NULL DEFAULT 'PAID',
        note NVARCHAR(255),
        paid_at DATETIME2,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );
END
GO

-- Bo sung bang khuyen mai (promotions - Nghiep vu ChinTyn)
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='promotions' and xtype='U')
BEGIN
    CREATE TABLE promotions (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        code VARCHAR(40) NOT NULL UNIQUE,
        name NVARCHAR(120) NOT NULL,
        discount_type VARCHAR(20) NOT NULL DEFAULT 'PERCENT',
        discount_value DECIMAL(12, 2) NOT NULL,
        minimum_spend DECIMAL(12, 2) NOT NULL DEFAULT 0,
        starts_at DATETIME2 NULL,
        ends_at DATETIME2 NULL,
        usage_limit INT NULL,
        usage_count INT NOT NULL DEFAULT 0,
        active BIT NOT NULL DEFAULT 1
    );
END
GO

-- Bo sung bang khach hang & tich diem (customers, loyalty_rewards, loyalty_entries)
IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='customers' and xtype='U')
BEGIN
    CREATE TABLE customers (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        name NVARCHAR(100) NOT NULL,
        phone VARCHAR(20) NOT NULL UNIQUE,
        email VARCHAR(120),
        loyalty_points INT NOT NULL DEFAULT 0,
        tier VARCHAR(20) NOT NULL DEFAULT 'SILVER',
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );
END
GO

IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='loyalty_rewards' and xtype='U')
BEGIN
    CREATE TABLE loyalty_rewards (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        code VARCHAR(40) NOT NULL UNIQUE,
        name NVARCHAR(120) NOT NULL,
        points_required INT NOT NULL,
        discount_amount DECIMAL(12, 2) NOT NULL DEFAULT 0,
        description NVARCHAR(255),
        active BIT NOT NULL DEFAULT 1
    );
END
GO

IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='loyalty_entries' and xtype='U')
BEGIN
    CREATE TABLE loyalty_entries (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        customer_id BIGINT NOT NULL,
        customer_name NVARCHAR(100),
        points_change INT NOT NULL,
        entry_type VARCHAR(20) NOT NULL,
        reference_code VARCHAR(60),
        description NVARCHAR(255),
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );
END
GO
