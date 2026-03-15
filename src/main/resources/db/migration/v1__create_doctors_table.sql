-- V2__create_doctors_table.sql
CREATE TABLE doctors (
                         id             BIGINT       NOT NULL AUTO_INCREMENT,
                         first_name     VARCHAR(100) NOT NULL,
                         last_name      VARCHAR(100) NOT NULL,
                         email          VARCHAR(255) NOT NULL,
                         phone          VARCHAR(20),
                         specialty      VARCHAR(100) NOT NULL,
                         license_number VARCHAR(50)  NOT NULL,
                         available      BOOLEAN      NOT NULL DEFAULT TRUE,
                         created_at     DATETIME     NOT NULL,
                         updated_at     DATETIME,
                         created_by     VARCHAR(255),
                         PRIMARY KEY (id),
                         CONSTRAINT uk_doctors_email          UNIQUE (email),
                         CONSTRAINT uk_doctors_license_number UNIQUE (license_number)
);