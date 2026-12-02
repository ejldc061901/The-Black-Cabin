CREATE TABLE cabin_settings (
    id BIGINT PRIMARY KEY,
    base_rate NUMERIC(12, 2) NOT NULL,
    cleaning_fee NUMERIC(12, 2) NOT NULL,
    service_fee_pct NUMERIC(5, 2) NOT NULL,
    weekend_surcharge_pct NUMERIC(5, 2) NOT NULL,
    check_in_time VARCHAR(16) NOT NULL,
    check_out_time VARCHAR(16) NOT NULL,
    max_guests INTEGER NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

INSERT INTO cabin_settings (id, base_rate, cleaning_fee, service_fee_pct, weekend_surcharge_pct,
                            check_in_time, check_out_time, max_guests, updated_at)
VALUES (1, 4500.00, 500.00, 10.00, 20.00, '2:00 PM', '11:00 AM', 3, now())
ON CONFLICT (id) DO NOTHING;

CREATE TABLE bookings (
    id UUID PRIMARY KEY,
    ref VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    phone VARCHAR(40) NOT NULL,
    email VARCHAR(160) NOT NULL,
    notes VARCHAR(1000),
    check_in DATE NOT NULL,
    check_out DATE NOT NULL,
    guests INTEGER NOT NULL,
    nights INTEGER NOT NULL,
    total NUMERIC(12, 2) NOT NULL,
    payment_provider VARCHAR(24) NOT NULL,
    status VARCHAR(24) NOT NULL,
    external_checkout_id VARCHAR(255),
    hold_expires_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_bookings_status ON bookings (status);
CREATE INDEX idx_bookings_check_in ON bookings (check_in);
CREATE INDEX idx_bookings_hold_expires ON bookings (hold_expires_at);
CREATE INDEX idx_bookings_created_at ON bookings (created_at);

CREATE TABLE blocked_dates (
    id BIGSERIAL PRIMARY KEY,
    blocked_on DATE NOT NULL UNIQUE,
    reason VARCHAR(255),
    source VARCHAR(16) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_blocked_dates_on ON blocked_dates (blocked_on);

CREATE TABLE processed_webhook_events (
    id BIGSERIAL PRIMARY KEY,
    provider VARCHAR(24) NOT NULL,
    event_id VARCHAR(255) NOT NULL,
    received_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uq_webhook_event UNIQUE (provider, event_id)
);

CREATE TABLE admin_users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(80) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(32) NOT NULL,
    enabled BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE cabin_photos (
    id BIGSERIAL PRIMARY KEY,
    url VARCHAR(500) NOT NULL,
    caption VARCHAR(200),
    tag VARCHAR(40),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_cabin_photos_created_at ON cabin_photos (created_at DESC);
