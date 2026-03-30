-- Active: 1769607001301@@127.0.0.1@3306@restaurant_db
-- Script de création de la base de données pour GestionRestaurantIAI
CREATE DATABASE IF NOT EXISTS restaurant_db;
USE restaurant_db;

-- 2.7 Gestion des utilisateurs
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL, -- Stocké en clair ou haché (ici simple pour T.P.)
    role VARCHAR(20) DEFAULT 'USER'
);

-- Insertion d'un utilisateur par défaut (admin / admin)
INSERT INTO users (login, password, role) VALUES ('admin', 'admin', 'ADMIN') 
ON DUPLICATE KEY UPDATE login=login;

SELECT * FROM users;

INSERT INTO users (login, password, role) VALUES ('Win', '0000', 'ADMIN') ;

-- 2.1 Gestion des produits et catégories
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    libelle VARCHAR(100) NOT NULL UNIQUE
);

-- Insertion de catégories par défaut
INSERT IGNORE INTO categories (libelle) VALUES 
('Boissons'), 
('Plats'), 
('Desserts');

CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    category_id INT NOT NULL,
    prix_vente DECIMAL(10, 2) NOT NULL CHECK (prix_vente > 0),
    stock_actuel INT NOT NULL DEFAULT 0 CHECK (stock_actuel >= 0),
    seuil_alerte INT NOT NULL DEFAULT 5,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
);

-- 2.2 Gestion du stock (Mouvements)
CREATE TABLE IF NOT EXISTS stock_movements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    type ENUM('ENTREE', 'SORTIE', 'VENTE') NOT NULL,
    quantite INT NOT NULL CHECK (quantite > 0),
    date_mouvement DATETIME DEFAULT CURRENT_TIMESTAMP,
    motif VARCHAR(255),
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- 2.3 Gestion des commandes clients
CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    date_commande DATETIME DEFAULT CURRENT_TIMESTAMP,
    etat ENUM('EN_COURS', 'VALIDÉE', 'ANNULÉE') DEFAULT 'EN_COURS',
    total DECIMAL(10, 2) DEFAULT 0.00
);

CREATE TABLE IF NOT EXISTS order_lines (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantite INT NOT NULL CHECK (quantite > 0),
    prix_unitaire DECIMAL(10, 2) NOT NULL,
    montant_ligne DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT
);