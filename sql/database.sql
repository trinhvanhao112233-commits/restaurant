CREATE DATABASE IF NOT EXISTS restaurant_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE restaurant_db;

CREATE TABLE IF NOT EXISTS dishes (
    id INT PRIMARY KEY,
    type VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL UNIQUE,
    currentPrice DOUBLE NOT NULL,
    status VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS combos (
    id INT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    comboPrice DOUBLE NOT NULL,
    status VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS combo_detail (
    comboId INT NOT NULL,
    dishId INT NOT NULL,
    quantity INT NOT NULL,
    note VARCHAR(255),
    PRIMARY KEY (comboId, dishId),
    FOREIGN KEY (comboId) REFERENCES combos(id) ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (dishId) REFERENCES dishes(id) ON UPDATE CASCADE ON DELETE CASCADE
);

-- Insert sample data
INSERT IGNORE INTO dishes (id, type, name, currentPrice, status) VALUES 
(1, 'Món chính', 'Gà rán', 35000, 'Sẵn sàng'),
(2, 'Đồ uống', 'Coca Cola', 15000, 'Sẵn sàng'),
(3, 'Món phụ', 'Khoai tây chiên', 20000, 'Tạm hết');

INSERT IGNORE INTO combos (id, name, description, comboPrice, status) VALUES 
(1, 'Combo Gà Vui Vẻ', '1 Gà rán + 1 Khoai tây chiên + 1 Coca', 65000, 'Sẵn sàng');

INSERT IGNORE INTO combo_detail (comboId, dishId, quantity, note) VALUES 
(1, 1, 1, 'Ít cay'),
(1, 2, 1, 'Đá riêng'),
(1, 3, 1, '');
