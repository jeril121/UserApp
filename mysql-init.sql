-- File: docker/mysql-init.sql

USE userapp;

-- Insert only if the admin user doesn't already exist
INSERT INTO users (id, name, email, password, gender, ip_address, country, role)
SELECT * FROM (
    SELECT 1, 'Admin', 'admin@gmail.com', '$2a$10$BB0Ekh8it5xGSX2AmRYMVu2xUT0/LJm9EyQbFZlRMVmaXFubUh.IS', 'Male', '127.0.0.1', 'India', 'ADMIN'
) AS tmp
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'admin@gmail.com'
);
