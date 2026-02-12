-- 1. Création de la base de données
CREATE DATABASE IF NOT EXISTS bank_db;
USE bank_db;

-- 2. Suppression des anciennes tables si elles existent pour repartir à neuf
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS transactions, accounts, bill_providers, users;
SET FOREIGN_KEY_CHECKS = 1;

-- 3. Table des UTILISATEURS (Fusion de 'users' et 'clients')
-- Contient à la fois les identifiants et les infos de profil
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'CLIENT') NOT NULL DEFAULT 'CLIENT',
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. Table des COMPTES (Liée aux utilisateurs)
CREATE TABLE accounts (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    balance DECIMAL(15, 2) DEFAULT 0.00,
    pin VARCHAR(4) DEFAULT '0000',
    account_type VARCHAR(20) DEFAULT 'Checking',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 5. Table des PRESTATAIRES (Services de paiement)
CREATE TABLE bill_providers (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    icon_name VARCHAR(50),
    description TEXT
);

-- 6. Table des TRANSACTIONS
CREATE TABLE transactions (
    id INT PRIMARY KEY AUTO_INCREMENT,
    account_id INT NOT NULL,
    type VARCHAR(20) NOT NULL, -- 'DEPOSIT', 'WITHDRAWAL', 'TRANSFER_IN', 'TRANSFER_OUT', 'BILL_PAYMENT'
    amount DECIMAL(15, 2) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE
);

-- ==========================================================
-- INSERTION DES DONNÉES (Basé sur tes captures d'écran)
-- ==========================================================

-- Insertion des Utilisateurs (Fusionnés)
INSERT INTO users (id, username, password, role, first_name, last_name, email, phone) VALUES 
(1, 'admin', 'admin', 'ADMIN', 'System', 'Admin', 'admin@hmitty.com', '0000000000'),
(2, 'momo', 'momo123', 'CLIENT', 'John', 'Doe', 'john.doe@mail.com', '0612345678'),
(3, 'alice_m', 'password123', 'CLIENT', 'Alice', 'Martin', 'alice.martin@mail.com', '0623456789'),
(4, 'bob_s', 'password123', 'CLIENT', 'Bob', 'Smith', 'bob.smith@mail.com', '0634567890'),
(5, 'clara_j', 'password123', 'CLIENT', 'Clara', 'Johnson', 'clara.johnson@mail.com', '0645678901'),
(7, 'hmitty_n', 'password123', 'CLIENT', 'Hmitty', 'Nizar', 'ninou@gmail.com', '063456678');

-- Insertion des Comptes (En gardant tes numéros ACC1001, etc.)
INSERT INTO accounts (user_id, account_number, balance, pin, account_type) VALUES 
(2, 'ACC1001', 4020.00, '1234', 'Checking'),
(2, 'ACC1002', 2738.00, '0000', 'Savings'),
(3, 'ACC1003', 6100.00, '0000', 'Checking'),
(7, 'ACC1007', 30200.00, '0000', 'Savings');

-- Insertion des Prestataires (Bill Providers)
INSERT INTO bill_providers (name, category, icon_name, description) VALUES 
('IAM / Orange', 'Telecom & Internet', 'wifi_icon', 'Recharge et factures mobiles'),
('Lydec / Redal', 'Water & Electricity', 'water_icon', 'Factures d''eau et d''électricité'),
('Vignette', 'Automobile Tax', 'car_icon', 'Taxe annuelle sur les véhicules'),
('Air Arabia', 'Flight Tickets', 'plane_icon', 'Réservation de billets d''avion'),
('ADM', 'Autoroutes du Maroc', 'highway_icon', 'Recharge Jawaz et péages'),
('Education', 'Tuition Fees', 'study_icon', 'Frais de scolarité et universités'),
('gym', 'sport', 'sport_icon', 'taxe mensuelle');

-- Insertion d'exemples de transactions
INSERT INTO transactions (account_id, type, amount, description, created_at) VALUES 
(1, 'DEPOSIT', 500.00, 'Initial deposit', '2026-01-28 16:43:50'),
(1, 'WITHDRAWAL', 100.00, 'ATM withdrawal', '2026-01-28 16:43:50'),
(3, 'TRANSFER_IN', 2500.00, 'From #9: Transfer to ACC1006', '2026-02-09 15:29:42');