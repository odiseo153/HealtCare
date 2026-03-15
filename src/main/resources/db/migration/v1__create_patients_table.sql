-- V1__create_patients_table.sql
CREATE TABLE patients (
                          id            BIGINT       NOT NULL AUTO_INCREMENT,
                          first_name    VARCHAR(100) NOT NULL,
                          last_name     VARCHAR(100) NOT NULL,
                          email         VARCHAR(255) NOT NULL,
                          phone         VARCHAR(20),
                          date_of_birth DATE         NOT NULL,
                          blood_type    VARCHAR(5),
                          address       VARCHAR(300),
                          active        BOOLEAN      NOT NULL DEFAULT TRUE,
                          created_at    DATETIME     NOT NULL,
                          updated_at    DATETIME,
                          created_by    VARCHAR(255),
                          PRIMARY KEY (id),
                          CONSTRAINT uk_patients_email UNIQUE (email)
);