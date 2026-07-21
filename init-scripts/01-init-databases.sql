-- 1. AUTH DATABASE
CREATE DATABASE IF NOT EXISTS `auth_db`;
USE `auth_db`;

CREATE TABLE IF NOT EXISTS `users` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `full_name` VARCHAR(100),
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `roles` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS `user_roles` (
    `user_id` BIGINT NOT NULL,
    `role_id` INT NOT NULL,
    PRIMARY KEY (`user_id`, `role_id`),
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id`),
    FOREIGN KEY (`role_id`) REFERENCES `roles`(`id`)
);

-- Insert sẵn data mẫu cho Auth
INSERT IGNORE INTO `roles` (`id`, `name`) VALUES (1, 'ROLE_USER'), (2, 'ROLE_ADMIN');


-- 2. INVENTORY DATABASE
CREATE DATABASE IF NOT EXISTS `inventory_db`;
USE `inventory_db`;

CREATE TABLE IF NOT EXISTS `products` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `sku_code` VARCHAR(50) NOT NULL UNIQUE,
    `name` VARCHAR(255) NOT NULL,
    `description` TEXT,
    `price` DECIMAL(13,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS `stocks` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `product_id` BIGINT NOT NULL,
    `quantity` INT NOT NULL DEFAULT 0,
    FOREIGN KEY (`product_id`) REFERENCES `products`(`id`)
);

-- Insert sẵn 1 sản phẩm mẫu để test
INSERT IGNORE INTO `products` (`id`, `sku_code`, `name`, `price`) VALUES (1, 'IPHONE_15', 'iPhone 15 Pro', 999.00);
INSERT IGNORE INTO `stocks` (`id`, `product_id`, `quantity`) VALUES (1, 1, 100);


-- 3. ORDER DATABASE
CREATE DATABASE IF NOT EXISTS `order_db`;
USE `order_db`;

CREATE TABLE IF NOT EXISTS `orders` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_number` VARCHAR(100) NOT NULL UNIQUE,
    `user_id` BIGINT NOT NULL,
    `total_amount` DECIMAL(13,2) NOT NULL,
    `status` VARCHAR(20) NOT NULL,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `order_items` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_id` BIGINT NOT NULL,
    `product_id` BIGINT NOT NULL,
    `price` DECIMAL(13,2) NOT NULL,
    `quantity` INT NOT NULL,
    FOREIGN KEY (`order_id`) REFERENCES `orders`(`id`)
);


-- 4. NOTIFICATION DATABASE
CREATE DATABASE IF NOT EXISTS `notification_db`;
USE `notification_db`;

CREATE TABLE IF NOT EXISTS `notification_logs` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `order_number` VARCHAR(100) NOT NULL,
    `recipient_email` VARCHAR(100) NOT NULL,
    `channel` VARCHAR(20) DEFAULT 'EMAIL',
    `message` TEXT NOT NULL,
    `status` VARCHAR(20) NOT NULL,
    `sent_at` DATETIME DEFAULT CURRENT_TIMESTAMP
);
