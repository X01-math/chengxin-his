CREATE TABLE IF NOT EXISTS sys_dept (
    id BIGSERIAL PRIMARY KEY,
    dept_name VARCHAR(100) NOT NULL,
    dept_code VARCHAR(50) NOT NULL,
    dept_type VARCHAR(20),
    enabled BOOLEAN DEFAULT TRUE,
    create_date DATE DEFAULT CURRENT_DATE,
    create_time TIME DEFAULT CURRENT_TIME,
    update_date DATE,
    update_time TIME
);

CREATE TABLE IF NOT EXISTS sys_title (
    id BIGSERIAL PRIMARY KEY,
    title_name VARCHAR(100) NOT NULL,
    reg_level VARCHAR(20),
    reg_fee NUMERIC(10, 2) DEFAULT 0,
    description VARCHAR(500),
    enabled BOOLEAN DEFAULT TRUE,
    create_date DATE DEFAULT CURRENT_DATE,
    create_time TIME DEFAULT CURRENT_TIME,
    update_date DATE,
    update_time TIME
);

CREATE TABLE IF NOT EXISTS sys_role (
    id BIGSERIAL PRIMARY KEY,
    role_name VARCHAR(100) NOT NULL,
    role_code VARCHAR(50) NOT NULL UNIQUE,
    remark VARCHAR(500),
    enabled BOOLEAN DEFAULT TRUE,
    create_date DATE DEFAULT CURRENT_DATE,
    create_time TIME DEFAULT CURRENT_TIME,
    update_date DATE,
    update_time TIME
);

CREATE TABLE IF NOT EXISTS sys_menu (
    id BIGSERIAL PRIMARY KEY,
    parent_id BIGINT,
    menu_name VARCHAR(100) NOT NULL,
    path VARCHAR(200),
    icon VARCHAR(100),
    sort INTEGER DEFAULT 0,
    enabled BOOLEAN DEFAULT TRUE,
    create_date DATE DEFAULT CURRENT_DATE,
    create_time TIME DEFAULT CURRENT_TIME,
    update_date DATE,
    update_time TIME
);

CREATE TABLE IF NOT EXISTS sys_role_menu (
    id BIGSERIAL PRIMARY KEY,
    role_id BIGINT NOT NULL,
    menu_id BIGINT NOT NULL,
    CONSTRAINT uk_role_menu UNIQUE (role_id, menu_id)
);

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGSERIAL PRIMARY KEY,
    real_name VARCHAR(100) NOT NULL,
    password VARCHAR(100) NOT NULL,
    phone VARCHAR(30),
    email VARCHAR(100),
    avatar VARCHAR(500),
    gender VARCHAR(10),
    dept_id BIGINT,
    title_id BIGINT,
    role_id BIGINT,
    employee_no VARCHAR(50) NOT NULL UNIQUE,
    birthday DATE,
    address VARCHAR(500),
    intro TEXT,
    login_time TIMESTAMP,
    pwd_update_time TIMESTAMP,
    enabled BOOLEAN DEFAULT TRUE,
    create_date DATE DEFAULT CURRENT_DATE,
    create_time TIME DEFAULT CURRENT_TIME,
    update_date DATE,
    update_time TIME
);

ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS role_id BIGINT;
ALTER TABLE sys_user ADD COLUMN IF NOT EXISTS patient_id BIGINT;

CREATE TABLE IF NOT EXISTS sys_dict (
    id BIGSERIAL PRIMARY KEY,
    dict_type VARCHAR(100) NOT NULL,
    dict_label VARCHAR(100) NOT NULL,
    dict_value VARCHAR(100) NOT NULL,
    sort INTEGER DEFAULT 0,
    remark VARCHAR(500),
    enabled BOOLEAN DEFAULT TRUE,
    create_date DATE DEFAULT CURRENT_DATE,
    create_time TIME DEFAULT CURRENT_TIME,
    update_date DATE,
    update_time TIME,
    CONSTRAINT uk_dict_value UNIQUE (dict_type, dict_value)
);

CREATE TABLE IF NOT EXISTS sys_patient (
    id BIGSERIAL PRIMARY KEY,
    patient_name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    birthday DATE,
    phone VARCHAR(30),
    id_card VARCHAR(30) UNIQUE,
    address VARCHAR(500),
    enabled BOOLEAN DEFAULT TRUE,
    create_date DATE DEFAULT CURRENT_DATE,
    create_time TIME DEFAULT CURRENT_TIME,
    update_date DATE,
    update_time TIME
);

CREATE TABLE IF NOT EXISTS sys_registration (
    id BIGSERIAL PRIMARY KEY,
    reg_no VARCHAR(50) NOT NULL UNIQUE,
    patient_id BIGINT NOT NULL,
    dept_id BIGINT,
    doctor_id BIGINT,
    title_id BIGINT,
    reg_fee NUMERIC(10, 2) DEFAULT 0,
    reg_date DATE NOT NULL,
    reg_period VARCHAR(10),
    reg_type VARCHAR(10),
    status VARCHAR(10) DEFAULT '1',
    remark VARCHAR(500),
    create_date DATE DEFAULT CURRENT_DATE,
    create_time TIME DEFAULT CURRENT_TIME,
    update_date DATE,
    update_time TIME
);

CREATE TABLE IF NOT EXISTS sys_schedule (
    id BIGSERIAL PRIMARY KEY,
    doctor_id BIGINT NOT NULL,
    dept_id BIGINT,
    work_date DATE NOT NULL,
    period VARCHAR(10) NOT NULL,
    start_time TIME,
    end_time TIME,
    quota INTEGER DEFAULT 20,
    booked_count INTEGER DEFAULT 0,
    remark VARCHAR(500),
    enabled BOOLEAN DEFAULT TRUE,
    create_date DATE DEFAULT CURRENT_DATE,
    create_time TIME DEFAULT CURRENT_TIME,
    update_date DATE,
    update_time TIME,
    CONSTRAINT uk_schedule UNIQUE (doctor_id, work_date, period)
);

CREATE TABLE IF NOT EXISTS sys_triage (
    id BIGSERIAL PRIMARY KEY,
    registration_id BIGINT NOT NULL UNIQUE,
    nurse_id BIGINT,
    priority VARCHAR(10) DEFAULT '1',
    temperature NUMERIC(4, 1),
    pulse INTEGER,
    blood_pressure VARCHAR(30),
    note VARCHAR(1000),
    triage_time TIMESTAMP
);

CREATE TABLE IF NOT EXISTS sys_queue (
    id BIGSERIAL PRIMARY KEY,
    registration_id BIGINT NOT NULL UNIQUE,
    queue_no VARCHAR(50) NOT NULL,
    status VARCHAR(10) DEFAULT '0',
    call_count INTEGER DEFAULT 0,
    last_call_time TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_registration_patient ON sys_registration(patient_id);
CREATE INDEX IF NOT EXISTS idx_registration_status ON sys_registration(status);
CREATE INDEX IF NOT EXISTS idx_schedule_date ON sys_schedule(work_date);
CREATE INDEX IF NOT EXISTS idx_queue_status ON sys_queue(status);

CREATE TABLE IF NOT EXISTS sys_payment (
    id BIGSERIAL PRIMARY KEY,
    payment_no VARCHAR(64) NOT NULL UNIQUE,
    registration_id BIGINT NOT NULL UNIQUE,
    patient_id BIGINT NOT NULL,
    amount NUMERIC(10, 2) DEFAULT 0,
    channel VARCHAR(20) DEFAULT 'MOCK',
    status VARCHAR(20) DEFAULT 'UNPAID',
    transaction_no VARCHAR(64),
    pay_time TIMESTAMP,
    refund_no VARCHAR(64),
    refund_time TIMESTAMP,
    refund_reason VARCHAR(500),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_payment_status ON sys_payment(status);
CREATE INDEX IF NOT EXISTS idx_payment_patient ON sys_payment(patient_id);

CREATE TABLE IF NOT EXISTS ai_chat_memory (
    id BIGSERIAL PRIMARY KEY,
    memory_id TEXT NOT NULL UNIQUE,
    messages_json JSONB NOT NULL,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
