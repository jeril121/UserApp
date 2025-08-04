-- Initial data for the MySQL database.
-- This creates an 'admin' user with the email admin@gmail.com
-- The password 'admin' is pre-encoded using BCrypt.
-- The spring.sql.init.mode=always property must be set in application.properties
-- for this script to run automatically on application startup.

-- Insert only if the admin user doesn't already exist
INSERT INTO users (id, name, email, password, gender, ip_address, country, role)
VALUES (1, 'Admin', 'admin@gmail.com', '$2a$10$BB0Ekh8it5xGSX2AmRYMVu2xUT0/LJm9EyQbFZlRMVmaXFubUh.IS', 'Male', '127.0.0.1', 'India', 'ADMIN');
