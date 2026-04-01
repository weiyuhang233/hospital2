CREATE DATABASE IF NOT EXISTS hospital DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hospital;
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(64),
    phone VARCHAR(32),
    student_no VARCHAR(64),
    staff_no VARCHAR(64),
    enabled TINYINT(1) DEFAULT 1,
    created_at DATETIME,
    updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS t_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(64) NOT NULL,
    description VARCHAR(255),
    created_at DATETIME,
    updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS t_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    created_at DATETIME,
    updated_at DATETIME,
    UNIQUE KEY uq_user_role (user_id, role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES t_user (id),
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES t_role (id)
);

-- 科室
CREATE TABLE IF NOT EXISTS t_dept (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    description VARCHAR(255),
    enabled TINYINT(1) DEFAULT 1,
    sort INT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_dept_name UNIQUE (name)
);

-- 医生（关联用户与科室）
CREATE TABLE IF NOT EXISTS t_doctor (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    dept_id BIGINT NOT NULL,
    name VARCHAR(64) NOT NULL,
    title VARCHAR(64),
    intro TEXT,
    enabled TINYINT(1) DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_doctor_user UNIQUE (user_id),
    CONSTRAINT fk_doctor_user FOREIGN KEY (user_id) REFERENCES t_user (id),
    CONSTRAINT fk_doctor_dept FOREIGN KEY (dept_id) REFERENCES t_dept (id),
    INDEX idx_doctor_dept (dept_id),
    INDEX idx_doctor_enabled (enabled)
);

-- 排班（带乐观锁版本，防止号源超卖）
CREATE TABLE IF NOT EXISTS t_schedule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    doctor_id BIGINT NOT NULL,
    dept_id BIGINT NOT NULL,
    schedule_date DATE NOT NULL,
    period VARCHAR(32) NOT NULL,         -- 如 MORNING/AFTERNOON/EVENING
    start_time TIME,
    end_time TIME,
    total_slots INT NOT NULL,
    remaining_slots INT NOT NULL,
    version INT NOT NULL DEFAULT 0,
    status VARCHAR(16) DEFAULT 'OPEN',   -- OPEN/CLOSED
    sign_deadline DATETIME,              -- 签到截止时间，用于回收号源
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_schedule_doctor FOREIGN KEY (doctor_id) REFERENCES t_doctor (id),
    CONSTRAINT fk_schedule_dept FOREIGN KEY (dept_id) REFERENCES t_dept (id),
    CONSTRAINT uq_schedule UNIQUE (doctor_id, schedule_date, period),
    INDEX idx_schedule_date (schedule_date),
    INDEX idx_schedule_doctor (doctor_id)
);

-- 预约（用户-排班唯一，含状态机）
CREATE TABLE IF NOT EXISTS t_appointment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    dept_id BIGINT NOT NULL,
    schedule_id BIGINT NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING', -- PENDING/SIGNED_IN/COMPLETED/CANCELLED/EXPIRED
    remark VARCHAR(255),
    sign_time DATETIME,
    finish_time DATETIME,
    cancel_time DATETIME,
    expire_time DATETIME,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_appointment_user FOREIGN KEY (user_id) REFERENCES t_user (id),
    CONSTRAINT fk_appointment_doctor FOREIGN KEY (doctor_id) REFERENCES t_doctor (id),
    CONSTRAINT fk_appointment_dept FOREIGN KEY (dept_id) REFERENCES t_dept (id),
    CONSTRAINT fk_appointment_schedule FOREIGN KEY (schedule_id) REFERENCES t_schedule (id),
    CONSTRAINT uq_appointment_user_schedule UNIQUE (user_id, schedule_id),
    INDEX idx_appointment_status (status),
    INDEX idx_appointment_user (user_id),
    INDEX idx_appointment_doctor (doctor_id)
);

-- 病历 / 就诊记录
CREATE TABLE IF NOT EXISTS t_medical_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    appointment_id BIGINT NOT NULL,
    doctor_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    diagnosis TEXT,        -- 可后续做加密
    prescription TEXT,
    advice TEXT,
    attachments TEXT,      -- JSON 数组或逗号分隔的附件URL
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_record_appointment FOREIGN KEY (appointment_id) REFERENCES t_appointment (id),
    CONSTRAINT fk_record_doctor FOREIGN KEY (doctor_id) REFERENCES t_doctor (id),
    CONSTRAINT fk_record_user FOREIGN KEY (user_id) REFERENCES t_user (id),
    CONSTRAINT uq_record_appointment UNIQUE (appointment_id),
    INDEX idx_record_user (user_id),
    INDEX idx_record_doctor (doctor_id)
);
SELECT id, doctor_id, dept_id, schedule_date, period, status, remaining_slots
FROM t_schedule
WHERE schedule_date >= CURDATE() AND status = 'OPEN';