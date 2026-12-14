CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(32) NOT NULL UNIQUE
);

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(160) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(160) NOT NULL,
    phone VARCHAR(32),
    role_id BIGINT NOT NULL REFERENCES roles(id),
    bus_company_id BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(128) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE bus_companies (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    address VARCHAR(255),
    phone VARCHAR(32),
    description TEXT,
    image_url VARCHAR(500),
    rating NUMERIC(3, 2) DEFAULT 4.5,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE buses (
    id BIGSERIAL PRIMARY KEY,
    bus_company_id BIGINT NOT NULL REFERENCES bus_companies(id),
    plate_number VARCHAR(32) NOT NULL UNIQUE,
    seat_type VARCHAR(64) NOT NULL,
    total_seats INT NOT NULL
);

CREATE TABLE stations (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    province VARCHAR(100),
    address VARCHAR(255),
    description TEXT,
    image_url VARCHAR(500)
);

CREATE TABLE routes (
    id BIGSERIAL PRIMARY KEY,
    from_city VARCHAR(120) NOT NULL,
    to_city VARCHAR(120) NOT NULL,
    origin_station_id BIGINT REFERENCES stations(id),
    destination_station_id BIGINT REFERENCES stations(id),
    distance_km INT,
    duration_minutes INT,
    base_price NUMERIC(12, 2) NOT NULL
);

CREATE INDEX idx_routes_from_to ON routes(from_city, to_city);

CREATE TABLE trips (
    id BIGSERIAL PRIMARY KEY,
    route_id BIGINT NOT NULL REFERENCES routes(id),
    bus_id BIGINT NOT NULL REFERENCES buses(id),
    bus_company_id BIGINT NOT NULL REFERENCES bus_companies(id),
    departure_date DATE NOT NULL,
    departure_time TIME NOT NULL,
    price NUMERIC(12, 2) NOT NULL,
    seat_type VARCHAR(64) NOT NULL,
    available_seats INT NOT NULL
);

CREATE INDEX idx_trips_date_route ON trips(departure_date, route_id);

CREATE TABLE trip_seats (
    id BIGSERIAL PRIMARY KEY,
    trip_id BIGINT NOT NULL REFERENCES trips(id) ON DELETE CASCADE,
    seat_no VARCHAR(16) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'AVAILABLE',
    held_until TIMESTAMPTZ,
    held_by_user_id BIGINT REFERENCES users(id),
    UNIQUE (trip_id, seat_no)
);

CREATE TABLE bookings (
    id BIGSERIAL PRIMARY KEY,
    ticket_code VARCHAR(32) NOT NULL UNIQUE,
    user_id BIGINT REFERENCES users(id),
    trip_id BIGINT NOT NULL REFERENCES trips(id),
    customer_name VARCHAR(160) NOT NULL,
    phone VARCHAR(32) NOT NULL,
    email VARCHAR(160),
    total_amount NUMERIC(12, 2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    hold_expires_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE booking_items (
    id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    trip_id BIGINT NOT NULL REFERENCES trips(id),
    seat_no VARCHAR(16) NOT NULL,
    price NUMERIC(12, 2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE UNIQUE INDEX uq_booking_items_active_seat
    ON booking_items(trip_id, seat_no)
    WHERE active = TRUE;

CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    booking_id BIGINT NOT NULL REFERENCES bookings(id),
    provider VARCHAR(64) NOT NULL,
    provider_ref VARCHAR(128) NOT NULL UNIQUE,
    amount NUMERIC(12, 2) NOT NULL,
    status VARCHAR(32) NOT NULL,
    needs_reconciliation BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE payment_events (
    id BIGSERIAL PRIMARY KEY,
    payment_id BIGINT NOT NULL REFERENCES payments(id),
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    event_type VARCHAR(64) NOT NULL,
    payload TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE posts (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    summary TEXT,
    content TEXT,
    image_url VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    actor_user_id BIGINT REFERENCES users(id),
    action VARCHAR(100) NOT NULL,
    target_type VARCHAR(64) NOT NULL,
    target_id VARCHAR(64),
    details TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

