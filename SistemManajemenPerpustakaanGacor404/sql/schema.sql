-- ============================================================
-- Sistem Manajemen Perpustakaan Digital Gacor404
-- Database Schema (MySQL)
-- ============================================================

CREATE DATABASE IF NOT EXISTS perpustakaan_gacor404
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE perpustakaan_gacor404;

-- ------------------------------------------------------------
-- Tabel users (admin & member)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS members;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(100) NOT NULL,
    role        ENUM('ADMIN', 'MEMBER') NOT NULL
);

-- ------------------------------------------------------------
-- Tabel members (detail anggota)
-- ------------------------------------------------------------
CREATE TABLE members (
    user_id     INT PRIMARY KEY,
    member_id   VARCHAR(20) NOT NULL UNIQUE,
    fine_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_members_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- Tabel books
-- ------------------------------------------------------------
CREATE TABLE books (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    author      VARCHAR(100) NOT NULL,
    publisher   VARCHAR(100),
    stock       INT          NOT NULL DEFAULT 0,
    status      VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE',
    CONSTRAINT chk_stock_non_negative CHECK (stock >= 0)
);

-- ------------------------------------------------------------
-- Tabel transactions (peminjaman & pengembalian)
-- ------------------------------------------------------------
CREATE TABLE transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    member_id      INT          NOT NULL,
    book_id        INT          NOT NULL,
    borrow_date    DATE         NOT NULL,
    return_date    DATE         NULL,
    status         VARCHAR(20)  NOT NULL DEFAULT 'BORROWED',
    fine           DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_trans_member
        FOREIGN KEY (member_id) REFERENCES users(id),
    CONSTRAINT fk_trans_book
        FOREIGN KEY (book_id) REFERENCES books(id)
);

-- ------------------------------------------------------------
-- Data awal (akun demo)
-- Password: admin123 / member123 (plain untuk demo kuliah)
-- ------------------------------------------------------------
INSERT INTO users (username, password, full_name, role) VALUES
('admin',   'admin123',  'Administrator Gacor404', 'ADMIN'),
('ridho',   'member123', 'Ridho Anggota',          'MEMBER'),
('budi',    'member123', 'Budi Santoso',           'MEMBER');

INSERT INTO members (user_id, member_id, fine_amount) VALUES
((SELECT id FROM users WHERE username = 'ridho'), 'MBR-001', 0.00),
((SELECT id FROM users WHERE username = 'budi'),  'MBR-002', 5000.00);

INSERT INTO books (title, author, publisher, stock, status) VALUES
('Pemrograman Berorientasi Objek', 'Rinaldi Munir', 'INFORMATIKA', 5, 'AVAILABLE'),
('Basis Data Lanjut',            'Fathansyah',    'ANDI',        3, 'AVAILABLE'),
('Algoritma dan Struktur Data',  'Thomas Cormen', 'ITB Press',   2, 'AVAILABLE'),
('Jaringan Komputer',            'Tanenbaum',     'Pearson',     0, 'UNAVAILABLE');

INSERT INTO transactions (member_id, book_id, borrow_date, return_date, status, fine) VALUES
((SELECT id FROM users WHERE username = 'ridho'),
 (SELECT id FROM books WHERE title = 'Pemrograman Berorientasi Objek'),
 '2026-05-01', NULL, 'BORROWED', 0.00),
((SELECT id FROM users WHERE username = 'budi'),
 (SELECT id FROM books WHERE title = 'Basis Data Lanjut'),
 '2026-04-10', '2026-04-25', 'RETURNED', 2500.00);
