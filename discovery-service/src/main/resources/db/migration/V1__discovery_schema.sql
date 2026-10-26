CREATE TABLE discovery_profiles (
 user_id UUID PRIMARY KEY,
 age_band VARCHAR(20),
 account_status VARCHAR(30),
 display_name VARCHAR(40),
 discoverable BOOLEAN NOT NULL DEFAULT FALSE,
 latitude DOUBLE PRECISION,
 longitude DOUBLE PRECISION,
 preferred_radius_km DOUBLE PRECISION,
 location_updated_at TIMESTAMPTZ,
 updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_discovery_profiles_eligibility ON discovery_profiles(age_band,account_status,discoverable);
CREATE TABLE discovery_interests (
 id UUID PRIMARY KEY,
 user_id UUID NOT NULL,
 interest_id VARCHAR(60) NOT NULL,
 CONSTRAINT uq_discovery_user_interest UNIQUE(user_id,interest_id)
);
CREATE INDEX idx_discovery_interests_interest ON discovery_interests(interest_id,user_id);
CREATE INDEX idx_discovery_interests_user ON discovery_interests(user_id);
