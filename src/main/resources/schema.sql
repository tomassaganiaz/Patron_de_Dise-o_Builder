/*
 * Esquema SQL para la base de datos del sistema bancario.
 * Se ejecuta automáticamente desde DatabaseManager.java al iniciar la aplicación,
 * pero también puede ejecutarse manualmente para inicializar la base de datos.
 *
 * CREATE DATABASE bancodb;
 * CREATE USER bancouser WITH PASSWORD 'bancopass';
 * GRANT ALL PRIVILEGES ON DATABASE bancodb TO bancouser;
 */

CREATE TABLE IF NOT EXISTS cuentas (
    id SERIAL PRIMARY KEY,
    titular VARCHAR(255) NOT NULL,
    dni VARCHAR(20) NOT NULL,
    tipo_cuenta VARCHAR(50) NOT NULL,
    moneda VARCHAR(10) NOT NULL,
    tarjeta_debito BOOLEAN DEFAULT FALSE,
    chequera BOOLEAN DEFAULT FALSE,
    home_banking BOOLEAN DEFAULT FALSE,
    limite_extraccion DECIMAL(15,2) DEFAULT 100000.00,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS logs_auditoria (
    id SERIAL PRIMARY KEY,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    nivel VARCHAR(10) DEFAULT 'INFO',
    mensaje TEXT NOT NULL
);
