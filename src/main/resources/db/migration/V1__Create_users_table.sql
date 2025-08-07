-- Initial migration to create users table
-- This migration creates the users table with all necessary columns and constraints
CREATE TABLE
    users (
        id BIGSERIAL PRIMARY KEY,
        username VARCHAR(255) NOT NULL UNIQUE,
        email VARCHAR(255) NOT NULL,
        full_name VARCHAR(255),
        created_at TIMESTAMP,
        is_active BOOLEAN DEFAULT TRUE
    );

-- Create index on username for faster lookups
CREATE INDEX idx_users_username ON users (username);

-- Create index on email for faster lookups
CREATE INDEX idx_users_email ON users (email);

-- Create index on created_at for time-based queries
CREATE INDEX idx_users_created_at ON users (created_at);
