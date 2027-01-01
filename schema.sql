-- This script creates empty tables. Initial records belong in seed.sql.

CREATE DATABASE IF NOT EXISTS barbershop_demo
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE barbershop_demo;

CREATE TABLE IF NOT EXISTS roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_roles_name UNIQUE (name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL, -- BCrypt hash, never a plaintext password.
    role_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id)
        REFERENCES roles (id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS services (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    price DECIMAL(8, 2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT chk_services_price CHECK (price > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS appointments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    service_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    appointment_date_time DATETIME NOT NULL,
    notes VARCHAR(500),
    PRIMARY KEY (id),
    -- One barber: a start time is reserved across all services and customers.
    CONSTRAINT uq_appointments_slot UNIQUE (appointment_date_time),
    CONSTRAINT fk_appointments_service FOREIGN KEY (service_id)
        REFERENCES services (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_appointments_user FOREIGN KEY (user_id)
        REFERENCES users (id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB;

-- Java will validate whole-hour starts, future booking/rescheduling,
-- opening hours and service availability before saving appointments.
