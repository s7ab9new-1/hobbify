CREATE TABLE identity_accounts (
 id UUID PRIMARY KEY,
 email_address VARCHAR(320) NOT NULL UNIQUE,
 password_hash VARCHAR(100) NOT NULL,
 birth_date DATE NOT NULL,
 age_band VARCHAR(16) NOT NULL CHECK (age_band IN ('CHILD','TEEN','ADULT','SENIOR')),
 account_status VARCHAR(32) NOT NULL CHECK (account_status IN ('ACTIVE','PENDING_GUARDIAN','GUARDIAN_DECLINED','SUSPENDED')),
 guardian_email VARCHAR(320),
 created_at TIMESTAMPTZ NOT NULL,
 updated_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE guardian_approvals (
 id UUID PRIMARY KEY,
 account_id UUID NOT NULL REFERENCES identity_accounts(id),
 guardian_email VARCHAR(320) NOT NULL,
 token_hash VARCHAR(64) NOT NULL UNIQUE,
 expires_at TIMESTAMPTZ NOT NULL,
 decided_at TIMESTAMPTZ,
 consent_granted BOOLEAN
);
CREATE TABLE identity_outbox_events (
 id UUID PRIMARY KEY,
 topic VARCHAR(120) NOT NULL,
 event_key VARCHAR(100) NOT NULL,
 event_type VARCHAR(100) NOT NULL,
 payload TEXT NOT NULL,
 created_at TIMESTAMPTZ NOT NULL,
 published_at TIMESTAMPTZ
);
CREATE INDEX idx_identity_outbox_pending ON identity_outbox_events(created_at) WHERE published_at IS NULL;


