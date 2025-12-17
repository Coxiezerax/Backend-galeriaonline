-- Crear base de datos si no existe
CREATE DATABASE IF NOT EXISTS tienda_db;
USE tienda_db;

-- Insertar roles si no existen
INSERT IGNORE INTO roles (id, nombre) VALUES (1, 'ROLE_ADMIN');
INSERT IGNORE INTO roles (id, nombre) VALUES (2, 'ROLE_USER');

-- Insertar usuario admin con contraseña encriptada (admin123)
-- BCrypt hash de "admin123": $2a$10$X5wFWMLszKwXp/lVIBOEXOKYlrMEOx/TJvGdj8Dn5/JJYvL8qXqKe
INSERT IGNORE INTO usuarios (id, username, password, email) 
VALUES (1, 'admin', '$2a$10$X5wFWMLszKwXp/lVIBOEXOKYlrMEOx/TJvGdj8Dn5/JJYvL8qXqKe', 'admin@tienda.com');

-- Insertar usuario normal con contraseña encriptada (user123)
-- BCrypt hash de "user123": $2a$10$YQmXnfvLPZOvP3qVZKZNwOQxJ8qXJ8qXJ8qXJ8qXJ8qXJ8qXJ8qXJ
INSERT IGNORE INTO usuarios (id, username, password, email) 
VALUES (2, 'user', '$2a$10$YQmXnfvLPZOvP3qVZKZNwOQxJ8qXJ8qXJ8qXJ8qXJ8qXJ8qXJ8qXJ', 'user@tienda.com');

-- Asignar rol ADMIN al usuario admin
INSERT IGNORE INTO usuarios_roles (usuario_id, rol_id) VALUES (1, 1);

-- Asignar rol USER al usuario normal
INSERT IGNORE INTO usuarios_roles (usuario_id, rol_id) VALUES (2, 2);
