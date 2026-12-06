CREATE TABLE IF NOT EXISTS organizations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    organization_name VARCHAR(255) NOT NULL,
    organization_email VARCHAR(255) NOT NULL UNIQUE,
    contact_phone VARCHAR(255) NOT NULL,
    organization_type VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL,
    city VARCHAR(255),
    state VARCHAR(255),
    pincode VARCHAR(255),
    status VARCHAR(255) NOT NULL,
    created_at DATETIME(6),
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255),
    role VARCHAR(255) NOT NULL,
    apartment_number VARCHAR(255),
    building_name VARCHAR(255),
    organization_id BIGINT,
    phone_verified BIT NOT NULL,
    status VARCHAR(255),
    created_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_users_organization FOREIGN KEY (organization_id) REFERENCES organizations(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS parcels (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tracking_number VARCHAR(255) UNIQUE,
    courier_name VARCHAR(255),
    sender_name VARCHAR(255),
    receiver_name VARCHAR(255),
    receiver_phone VARCHAR(255),
    apartment_number VARCHAR(255),
    building_name VARCHAR(255),
    parcel_description VARCHAR(255),
    status VARCHAR(255),
    storage_location VARCHAR(255),
    received_at DATETIME(6),
    created_at DATETIME(6),
    delivered_to VARCHAR(255),
    delivered_at DATETIME(6),
    organization_id BIGINT,
    resident_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_parcels_organization FOREIGN KEY (organization_id) REFERENCES organizations(id),
    CONSTRAINT fk_parcels_resident FOREIGN KEY (resident_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS delivery_slots (
    id BIGINT NOT NULL AUTO_INCREMENT,
    parcel_id BIGINT NOT NULL,
    resident_id BIGINT NOT NULL,
    organization_id BIGINT NOT NULL,
    delivery_date DATE,
    start_time TIME,
    end_time TIME,
    status VARCHAR(255),
    notes VARCHAR(255),
    created_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_slots_parcel FOREIGN KEY (parcel_id) REFERENCES parcels(id),
    CONSTRAINT fk_slots_resident FOREIGN KEY (resident_id) REFERENCES users(id),
    CONSTRAINT fk_slots_organization FOREIGN KEY (organization_id) REFERENCES organizations(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS delivery_slot_availabilities (
    id BIGINT NOT NULL AUTO_INCREMENT,
    organization_id BIGINT NOT NULL,
    delivery_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    capacity INT NOT NULL,
    active BIT NOT NULL,
    created_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_availability_organization FOREIGN KEY (organization_id) REFERENCES organizations(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS booking_audits (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    action VARCHAR(255) NOT NULL,
    reason VARCHAR(255),
    performed_by_user_id BIGINT,
    previous_date DATE,
    previous_start_time TIME,
    previous_end_time TIME,
    new_date DATE,
    new_start_time TIME,
    new_end_time TIME,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_audit_booking FOREIGN KEY (booking_id) REFERENCES delivery_slots(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type VARCHAR(255) NOT NULL,
    message VARCHAR(255) NOT NULL,
    read_status BIT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    token VARCHAR(255) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    used BIT NOT NULL,
    created_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_reset_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS deliveries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tracking_number VARCHAR(255),
    sender_name VARCHAR(255),
    receiver_name VARCHAR(255),
    receiver_phone VARCHAR(255),
    delivery_address VARCHAR(255),
    parcel_description VARCHAR(255),
    status VARCHAR(255),
    estimated_arrival DATETIME(6),
    receiver_available_from DATETIME(6),
    receiver_available_until DATETIME(6),
    delivery_agent VARCHAR(255),
    delivery_notes VARCHAR(255),
    created_at DATETIME(6),
    PRIMARY KEY (id)
) ENGINE=InnoDB;
