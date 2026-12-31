CREATE DATABASE IF NOT EXISTS servicewatch;
USE servicewatch;

CREATE TABLE IF NOT EXISTS applications (
                                            service_id         VARCHAR(50)  PRIMARY KEY,
    name               VARCHAR(100) NOT NULL,
    host               VARCHAR(255) NOT NULL,
    health_port        INT          NOT NULL,
    monitoring_enabled BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at         DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    CHECK (health_port BETWEEN 1 AND 65535)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS logs (
                                    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                                    service_id      VARCHAR(50)  NOT NULL,
    event_timestamp DATETIME(3)  NOT NULL,
    received_at     DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    severity        ENUM('DEBUG','INFO','WARN','ERROR') NOT NULL,
    message         TEXT         NOT NULL,
    INDEX idx_logs_service_time (service_id, event_timestamp),
    INDEX idx_logs_severity (severity),
    CONSTRAINT fk_logs_app FOREIGN KEY (service_id) REFERENCES applications(service_id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS health_checks (
                                             id               BIGINT AUTO_INCREMENT PRIMARY KEY,
                                             service_id       VARCHAR(50) NOT NULL,
    checked_at       DATETIME(3) NOT NULL,
    status           ENUM('UNKNOWN','UP','DOWN') NOT NULL,
    response_time_ms INT NULL,
    failure_reason   VARCHAR(500) NULL,
    INDEX idx_health_service_time (service_id, checked_at),
    CONSTRAINT fk_health_app FOREIGN KEY (service_id) REFERENCES applications(service_id)
    ) ENGINE=InnoDB;
