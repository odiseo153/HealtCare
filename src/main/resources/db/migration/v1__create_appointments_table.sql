-- V4__create_appointments_table.sql
CREATE TABLE appointments (
                              id           BIGINT        NOT NULL AUTO_INCREMENT,
                              patient_id   BIGINT        NOT NULL,
                              doctor_id    BIGINT        NOT NULL,
                              scheduled_at DATETIME      NOT NULL,
                              status       VARCHAR(20)   NOT NULL DEFAULT 'SCHEDULED',
                              reason       VARCHAR(500)  NOT NULL,
                              notes        VARCHAR(1000),
                              created_at   DATETIME      NOT NULL,
                              updated_at   DATETIME,
                              created_by   VARCHAR(255),
                              PRIMARY KEY (id),
                              CONSTRAINT fk_appointments_patient
                                  FOREIGN KEY (patient_id) REFERENCES patients(id),
                              CONSTRAINT fk_appointments_doctor
                                  FOREIGN KEY (doctor_id)  REFERENCES doctors(id)
);