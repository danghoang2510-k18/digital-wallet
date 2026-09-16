CREATE TABLE users (
    id UUID PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE roles (
    name VARCHAR(255) PRIMARY KEY,
    description VARCHAR(255)
);

CREATE TABLE permissions (
    name VARCHAR(255) PRIMARY KEY,
    description VARCHAR(255)
);

CREATE TABLE roles_permissions (
    role_name VARCHAR(255) NOT NULL,
    permission_name VARCHAR(255) NOT NULL,

    PRIMARY KEY (role_name, permission_name),

    CONSTRAINT fk_role_permissions_role
        FOREIGN KEY (role_name)
        REFERENCES roles(name),

    CONSTRAINT fk_role_permissions_permission
        FOREIGN KEY (permission_name)
        REFERENCES permissions(name)
);

CREATE TABLE users_roles (
    user_id UUID NOT NULL,
    role_name VARCHAR(255) NOT NULL,

    PRIMARY KEY (user_id, role_name),

    CONSTRAINT fk_user_roles_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT fk_user_roles_role
        FOREIGN KEY (role_name)
        REFERENCES roles(name)
);

CREATE TABLE wallets (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    balance NUMERIC(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    version BIGINT,
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE,

    CONSTRAINT fk_wallet_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
);

CREATE TABLE top_up_transactions (
    id UUID PRIMARY KEY,
    amount NUMERIC(19, 2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    idempotency_key VARCHAR(255),
    external_reference VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE,

    wallet_id UUID NOT NULL,

    CONSTRAINT fk_top_up_wallet
        FOREIGN KEY (wallet_id)
        REFERENCES wallets(id),

    CONSTRAINT uk_top_up_wallet_idempotency
        UNIQUE (wallet_id, idempotency_key)
);

CREATE TABLE transfer_transactions (
    id UUID PRIMARY KEY,
    amount NUMERIC(19, 2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    idempotency_key VARCHAR(255),
    external_reference VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE,

    sender_wallet_id UUID NOT NULL,
    receiver_wallet_id UUID NOT NULL,
    description VARCHAR(255),

    CONSTRAINT fk_transfer_sender_wallet
        FOREIGN KEY (sender_wallet_id)
        REFERENCES wallets(id),

    CONSTRAINT fk_transfer_receiver_wallet
        FOREIGN KEY (receiver_wallet_id)
        REFERENCES wallets(id),

    CONSTRAINT uk_transfer_sender_idempotency
        UNIQUE (sender_wallet_id, idempotency_key)
);

CREATE TABLE withdraw_transactions (
    id UUID PRIMARY KEY,
    amount NUMERIC(19, 2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    idempotency_key VARCHAR(255),
    external_reference VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE,

    wallet_id UUID NOT NULL,
    bank_account_number VARCHAR(255) NOT NULL,
    bank_code VARCHAR(255) NOT NULL,

    CONSTRAINT fk_withdraw_wallet
        FOREIGN KEY (wallet_id)
        REFERENCES wallets(id),

    CONSTRAINT uk_withdraw_wallet_idempotency
        UNIQUE (wallet_id, idempotency_key)
);

CREATE TABLE ledger_entries (
    id UUID PRIMARY KEY,
    wallet_id UUID NOT NULL,
    type VARCHAR(30) NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    balance_before NUMERIC(19, 2) NOT NULL,
    balance_after NUMERIC(19, 2) NOT NULL,
    reference_id UUID,
    created_at TIMESTAMP WITH TIME ZONE,

    CONSTRAINT fk_ledger_wallet
        FOREIGN KEY (wallet_id)
        REFERENCES wallets(id)
);

CREATE TABLE outbox_events (
    id UUID PRIMARY KEY,
    transaction_type VARCHAR(30) NOT NULL,
    transaction_id UUID NOT NULL,
    transaction_status VARCHAR(30) NOT NULL,
    payload TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    published_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_outbox_status_created_at
    ON outbox_events(status, created_at);

CREATE TABLE processed_events (
    event_id UUID PRIMARY KEY,
    processed_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE notifications (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT,
    status VARCHAR(20) NOT NULL,
    reference_id UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    read_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_notification_user_created_at
    ON notifications(user_id, created_at);

CREATE INDEX idx_notification_user_status
    ON notifications(user_id, status);