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
        payment_method VARCHAR(30) NOT NULL DEFAULT 'CASH',
        status VARCHAR(30) NOT NULL DEFAULT 'PAID',
        note NVARCHAR(255),
        paid_at DATETIME2,
        created_at DATETIME2 NOT NULL DEFAULT GETDATE()
    );
END
GO
