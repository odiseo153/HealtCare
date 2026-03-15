-- V3__create_users_table.sql
CREATE TABLE users (
                       id       BIGINT       NOT NULL AUTO_INCREMENT,
                       email    VARCHAR(255) NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       role     VARCHAR(50)  NOT NULL,
                       enabled  BOOLEAN      NOT NULL DEFAULT TRUE,
                       PRIMARY KEY (id),
                       CONSTRAINT uk_users_email UNIQUE (email)
);