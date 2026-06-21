-- SERDS Database Schema
-- Run this once to create all tables

CREATE TABLE IF NOT EXISTS users (
    user_id      VARCHAR(32)  PRIMARY KEY,
    full_name    VARCHAR(120) NOT NULL,
    username     VARCHAR(60)  NOT NULL UNIQUE,
    password_hash VARCHAR(128) NOT NULL,
    is_active    BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS roles (
    role_id   INT         AUTO_INCREMENT PRIMARY KEY,
    role_name VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id VARCHAR(32) NOT NULL,
    role_id INT         NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (role_id) REFERENCES roles(role_id)
);

CREATE TABLE IF NOT EXISTS citizen_profiles (
    phone             VARCHAR(20)  PRIMARY KEY,
    full_name         VARCHAR(120) NOT NULL,
    sex               VARCHAR(10)  NOT NULL DEFAULT 'Male',
    emergency_contact VARCHAR(120),
    address           VARCHAR(180),
    sub_city          VARCHAR(80)
);

CREATE TABLE IF NOT EXISTS incidents (
    incident_id    VARCHAR(32)  PRIMARY KEY,
    incident_type  VARCHAR(40)  NOT NULL,
    alert_type     VARCHAR(20)  NOT NULL DEFAULT 'CALL',
    priority_level VARCHAR(20)  NOT NULL DEFAULT 'MEDIUM',
    status         VARCHAR(30)  NOT NULL DEFAULT 'REPORTED',
    reporter_name  VARCHAR(120),
    reporter_sex   VARCHAR(10),
    reporter_phone VARCHAR(20),
    address        TEXT,
    sub_city       VARCHAR(80),
    latitude       DOUBLE       DEFAULT 0,
    longitude      DOUBLE       DEFAULT 0,
    description    TEXT,
    created_by     VARCHAR(32),
    created_at     DATETIME     NOT NULL DEFAULT NOW(),
    updated_at     DATETIME     NOT NULL DEFAULT NOW(),
    FOREIGN KEY (created_by) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS responder_units (
    unit_id                VARCHAR(32)  PRIMARY KEY,
    unit_name              VARCHAR(120) NOT NULL,
    agency_type            VARCHAR(30)  NOT NULL,
    status                 VARCHAR(30)  NOT NULL DEFAULT 'AVAILABLE',
    sub_city               VARCHAR(80),
    latitude               DOUBLE       DEFAULT 0,
    longitude              DOUBLE       DEFAULT 0,
    assigned_responder_id  VARCHAR(32),
    FOREIGN KEY (assigned_responder_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS unit_resources (
    id            INT         AUTO_INCREMENT PRIMARY KEY,
    unit_id       VARCHAR(32) NOT NULL,
    resource_type VARCHAR(80) NOT NULL,
    quantity      INT         NOT NULL DEFAULT 1,
    FOREIGN KEY (unit_id) REFERENCES responder_units(unit_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS hospitals (
    hospital_id        VARCHAR(32)  PRIMARY KEY,
    name               VARCHAR(120) NOT NULL,
    sub_city           VARCHAR(80),
    phone              VARCHAR(40),
    latitude           DOUBLE       DEFAULT 0,
    longitude          DOUBLE       DEFAULT 0,
    available_beds     INT          DEFAULT 0,
    emergency_capacity INT          DEFAULT 0,
    last_updated       DATETIME     DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS dispatch_orders (
    dispatch_id VARCHAR(32) PRIMARY KEY,
    incident_id VARCHAR(32) NOT NULL,
    unit_id     VARCHAR(32) NOT NULL,
    issued_by   VARCHAR(32) NOT NULL,
    status      VARCHAR(30) NOT NULL DEFAULT 'ISSUED',
    notes       TEXT,
    issued_at   DATETIME    NOT NULL DEFAULT NOW(),
    FOREIGN KEY (incident_id) REFERENCES incidents(incident_id) ON DELETE CASCADE,
    FOREIGN KEY (unit_id)     REFERENCES responder_units(unit_id),
    FOREIGN KEY (issued_by)   REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS hospital_notifications (
    id          INT         AUTO_INCREMENT PRIMARY KEY,
    incident_id VARCHAR(32) NOT NULL,
    hospital_id VARCHAR(32) NOT NULL,
    sent_by     VARCHAR(32) NOT NULL,
    sent_at     DATETIME    NOT NULL DEFAULT NOW(),
    FOREIGN KEY (incident_id) REFERENCES incidents(incident_id) ON DELETE CASCADE,
    FOREIGN KEY (hospital_id) REFERENCES hospitals(hospital_id),
    FOREIGN KEY (sent_by)     REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS incident_reports (
    report_id    VARCHAR(32) PRIMARY KEY,
    incident_id  VARCHAR(32) NOT NULL,
    submitted_by VARCHAR(32) NOT NULL,
    content      TEXT        NOT NULL,
    submitted_at DATETIME    NOT NULL DEFAULT NOW(),
    FOREIGN KEY (incident_id)  REFERENCES incidents(incident_id) ON DELETE CASCADE,
    FOREIGN KEY (submitted_by) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS audit_log (
    id             INT         AUTO_INCREMENT PRIMARY KEY,
    actor_username VARCHAR(60),
    action         VARCHAR(120) NOT NULL,
    target         VARCHAR(120),
    details        TEXT,
    logged_at      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
