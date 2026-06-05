-- Active: 1779228635244@@127.0.0.1@3306@db_contact_kt
-- ==========================================
-- DATABASE SCHEMA: belajar_restful_api
-- Spring Boot Kotlin + MySQL
-- ==========================================

-- Buat database (jalankan sekali)
CREATE DATABASE IF NOT EXISTS belajar_restful_api
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE belajar_restful_api;

-- ==========================================
-- TABEL USERS
-- ==========================================
-- Menyimpan data user termasuk password hash dan token autentikasi
CREATE TABLE IF NOT EXISTS users (
    username    VARCHAR(100)    NOT NULL,
    password    VARCHAR(255)    NOT NULL,       -- BCrypt hash
    name        VARCHAR(100)    NOT NULL,
    token       VARCHAR(255)    UNIQUE,         -- UUID token, NULL jika belum login
    PRIMARY KEY (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Index untuk pencarian cepat berdasarkan token
CREATE INDEX idx_users_token ON users(token);

-- ==========================================
-- TABEL CONTACTS
-- ==========================================
-- Menyimpan kontak yang dimiliki setiap user
CREATE TABLE IF NOT EXISTS contacts (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    username    VARCHAR(100)    NOT NULL,       -- FK ke users
    first_name  VARCHAR(100)    NOT NULL,
    last_name   VARCHAR(100),
    email       VARCHAR(150),
    phone       VARCHAR(20),
    PRIMARY KEY (id),
    CONSTRAINT fk_contacts_users
        FOREIGN KEY (username) REFERENCES users(username)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Index untuk pencarian kontak berdasarkan user
CREATE INDEX idx_contacts_username ON contacts(username);

-- ==========================================
-- TABEL ADDRESSES
-- ==========================================
-- Menyimpan alamat yang dimiliki setiap kontak
CREATE TABLE IF NOT EXISTS addresses (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    contact_id  BIGINT          NOT NULL,       -- FK ke contacts
    street      VARCHAR(200),
    city        VARCHAR(100),
    province    VARCHAR(100),
    country     VARCHAR(100)    NOT NULL,
    postal_code VARCHAR(10),
    PRIMARY KEY (id),
    CONSTRAINT fk_addresses_contacts
        FOREIGN KEY (contact_id) REFERENCES contacts(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Index untuk pencarian alamat berdasarkan kontak
CREATE INDEX idx_addresses_contact_id ON addresses(contact_id);
