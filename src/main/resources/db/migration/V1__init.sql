-- src/main/resources/db/migration/V1__Initial_Schema.sql

CREATE TABLE roles (
                       id SERIAL PRIMARY KEY,
                       name VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       passport_identifier VARCHAR(255) UNIQUE NOT NULL,
                       phone_number VARCHAR(255) UNIQUE NOT NULL,
                       full_name VARCHAR(255),
                       email VARCHAR(255) UNIQUE,
                       photo_url VARCHAR(255),
                       enabled BOOLEAN NOT NULL DEFAULT true
);

CREATE TABLE users_roles (
                             user_id BIGINT NOT NULL REFERENCES users(id),
                             role_id INT NOT NULL REFERENCES roles(id),
                             PRIMARY KEY (user_id, role_id)
);

CREATE TABLE properties (
                            id BIGSERIAL PRIMARY KEY,
                            owner_id BIGINT NOT NULL REFERENCES users(id),
                            property_type VARCHAR(50) NOT NULL,
                            object_type VARCHAR(50) NOT NULL,
                            full_address VARCHAR(512) NOT NULL
);

CREATE TABLE applications (
                              id BIGSERIAL PRIMARY KEY,
                              applicant_id BIGINT NOT NULL REFERENCES users(id),
                              property_id BIGINT NOT NULL REFERENCES properties(id),
                              operation_type VARCHAR(50) NOT NULL,
                              status VARCHAR(50) NOT NULL,
                              rejection_reason VARCHAR(1024),
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE attachments (
                             id BIGSERIAL PRIMARY KEY,
                             application_id BIGINT NOT NULL REFERENCES applications(id),
                             category VARCHAR(50) NOT NULL,
                             file_path VARCHAR(512) NOT NULL,
                             original_file_name VARCHAR(255) NOT NULL,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE acts (
                      id BIGSERIAL PRIMARY KEY,
                      application_id BIGINT NOT NULL REFERENCES applications(id),
                      inspection_date_1 DATE NOT NULL,
                      inspection_date_2 DATE NOT NULL,
                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE application_history (
                                     id BIGSERIAL PRIMARY KEY,
                                     application_id BIGINT NOT NULL REFERENCES applications(id),
                                     status VARCHAR(50) NOT NULL,
                                     description TEXT,
                                     actor_name VARCHAR(255),
                                     event_timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- INITIAL DATA
INSERT INTO roles (id, name) VALUES (1, 'ROLE_CLIENT'), (2, 'ROLE_ZHES'), (3, 'ROLE_BTI');

-- Test users
INSERT INTO users (id, passport_identifier, phone_number, full_name, email, enabled) VALUES
                                                                                         (1, 'BM1234567', '+375(29)111-11-11', 'Иванов Иван Иванович', 'client@test.com', true),
                                                                                         (2, 'ZHES_ADMIN', '+375(44)222-22-22', 'Петров Петр Петрович', 'zhes@test.com', true),
                                                                                         (3, 'BTI_ADMIN', '+375(33)333-33-33', 'Сидоров Сидор Сидорович', 'bti@test.com', true);

INSERT INTO users_roles (user_id, role_id) VALUES (1, 1), (2, 2), (3, 3);

-- Test property for client
INSERT INTO properties (owner_id, property_type, object_type, full_address) VALUES
    (1, 'APARTMENT', 'RESIDENTIAL', 'Минская область, г. Минск, улица Якуба Коласа, дом 8, квартира 28');