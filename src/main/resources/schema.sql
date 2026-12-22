CREATE TABLE IF NOT EXISTS leave_balances (
                                              id BIGSERIAL PRIMARY KEY,
                                              employee_id VARCHAR(32) NOT NULL,
    leave_type VARCHAR(32) NOT NULL,
    balance_days INTEGER NOT NULL DEFAULT 0,

    UNIQUE (employee_id, leave_type),
    CHECK (balance_days >= 0)
    );

CREATE TABLE IF NOT EXISTS leave_applications (
    application_id UUID PRIMARY KEY,
    employee_id VARCHAR(32) NOT NULL,
    leave_type VARCHAR(32) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    number_of_days BIGINT NOT NULL,
    reason VARCHAR(500),
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
    );

INSERT INTO leave_balances
(employee_id, leave_type, balance_days)
VALUES
    ('EMP101', 'CASUAL_LEAVE', 8),
    ('EMP102', 'CASUAL_LEAVE', 4),
    ('EMP103', 'CASUAL_LEAVE', 0)
    ON CONFLICT (employee_id, leave_type) DO NOTHING;