-- Script for initializing the ISDCM Lab 3 Database (Derby)
-- Run this in your SQL Client connected to: jdbc:derby://localhost:1527/pr2;create=true

CREATE TABLE usuarios (
    nombre VARCHAR(50),
    apellidos VARCHAR(100),
    email VARCHAR(100),
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(50)
);

CREATE TABLE videos (
    id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
    titulo VARCHAR(100),
    autor VARCHAR(100),
    fecha_creacion DATE,
    duracion VARCHAR(10),
    reproducciones INT DEFAULT 0,
    descripcion VARCHAR(500),
    formato VARCHAR(20)
);

-- Insert a default admin user
INSERT INTO usuarios (nombre, apellidos, email, username, password) 
VALUES ('Admin', 'ISDCM', 'admin@example.com', 'admin', '1234');

-- Insert some sample videos
INSERT INTO videos (titulo, autor, fecha_creacion, duracion, descripcion, formato)
VALUES ('Big Buck Bunny', 'Blender Foundation', '2023-05-17', '00:09:56', 'Animated short film', 'MP4');
