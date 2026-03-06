CREATE TABLE IF NOT EXISTS user_account (
    user_id VARCHAR(64) PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL,
    activation_code VARCHAR(64),
    reset_code VARCHAR(32),
    reset_code_expires_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS session_token (
    token VARCHAR(128) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL,
    issued_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_session_token_user_id ON session_token(user_id);

CREATE TABLE IF NOT EXISTS reset_token (
    token VARCHAR(128) PRIMARY KEY,
    user_id VARCHAR(64) NOT NULL,
    issued_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_reset_token_user_id ON reset_token(user_id);
