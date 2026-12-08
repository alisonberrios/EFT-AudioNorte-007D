CREATE DATABASE IF NOT EXISTS audio_norte
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE audio_norte;

CREATE TABLE IF NOT EXISTS artista (
                                       codigo_artista VARCHAR(8) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL UNIQUE,
    CONSTRAINT ck_artista_codigo CHECK (codigo_artista LIKE 'ENT-%' AND CHAR_LENGTH(codigo_artista) = 8),
    CONSTRAINT ck_artista_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT ck_artista_correo CHECK (CHAR_LENGTH(TRIM(correo)) > 0)
    );

CREATE TABLE IF NOT EXISTS orden_audio (
                                           codigo VARCHAR(8) PRIMARY KEY,
    descripcion VARCHAR(200) NOT NULL,
    cantidad_sesiones INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
    tipo VARCHAR(20) NOT NULL,
    codigo_artista VARCHAR(8) NOT NULL,
    CONSTRAINT fk_orden_artista FOREIGN KEY (codigo_artista)
    REFERENCES artista(codigo_artista),
    CONSTRAINT ck_orden_codigo CHECK (codigo LIKE 'AUD-%' AND CHAR_LENGTH(codigo) = 8),
    CONSTRAINT ck_orden_descripcion CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
    CONSTRAINT ck_orden_sesiones CHECK (cantidad_sesiones BETWEEN 1 AND 100),
    CONSTRAINT ck_orden_estado CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),
    CONSTRAINT ck_orden_tipo CHECK (tipo IN ('Grabacion', 'Mezcla'))
    );

CREATE TABLE IF NOT EXISTS grabacion (
                                         codigo VARCHAR(8) PRIMARY KEY,
    pistas INT NOT NULL,
    formato VARCHAR(10) NOT NULL,
    CONSTRAINT fk_grabacion_orden FOREIGN KEY (codigo)
    REFERENCES orden_audio(codigo) ON DELETE CASCADE,
    CONSTRAINT ck_grabacion_pistas CHECK (pistas BETWEEN 1 AND 500),
    CONSTRAINT ck_grabacion_formato CHECK (formato IN ('mono', 'estereo'))
    );

CREATE TABLE IF NOT EXISTS mezcla (
                                      codigo VARCHAR(8) PRIMARY KEY,
    genero VARCHAR(20) NOT NULL,
    entrega VARCHAR(20) NOT NULL,
    CONSTRAINT fk_mezcla_orden FOREIGN KEY (codigo)
    REFERENCES orden_audio(codigo) ON DELETE CASCADE,
    CONSTRAINT ck_mezcla_genero CHECK (genero IN ('voz', 'instrumental')),
    CONSTRAINT ck_mezcla_entrega CHECK (entrega IN ('digital', 'masterizada'))
    );

-- Datos ficticios iniciales para comprobar las relaciones.
INSERT IGNORE INTO artista (codigo_artista, nombre, correo) VALUES
('ENT-0001', 'Carlos Soto', 'carlos.soto@ejemplo.cl'),
('ENT-0002', 'Maria Perez', 'maria.perez@ejemplo.cl');

INSERT IGNORE INTO orden_audio
(codigo, descripcion, cantidad_sesiones, estado, tipo, codigo_artista) VALUES
('AUD-0001', 'Grabacion de album', 2, 'Pendiente', 'Grabacion', 'ENT-0001'),
('AUD-0002', 'Mezcla instrumental', 3, 'En proceso', 'Mezcla', 'ENT-0002');

INSERT IGNORE INTO grabacion (codigo, pistas, formato)
VALUES ('AUD-0001', 10, 'estereo');

INSERT IGNORE INTO mezcla (codigo, genero, entrega)
VALUES ('AUD-0002', 'instrumental', 'masterizada');
