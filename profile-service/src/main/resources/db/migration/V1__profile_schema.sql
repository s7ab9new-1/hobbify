CREATE TABLE user_profiles (
 user_id UUID PRIMARY KEY,
 display_name VARCHAR(40) NOT NULL,
 bio VARCHAR(500),
 discoverable BOOLEAN NOT NULL DEFAULT FALSE,
 created_at TIMESTAMPTZ NOT NULL,
 updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE hobbies (
 interest_id VARCHAR(60) PRIMARY KEY,
 name VARCHAR(80) NOT NULL,
 category VARCHAR(40) NOT NULL,
 active BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT INTO hobbies (interest_id,name,category) VALUES
 ('badminton','Badminton','Sports'),
 ('basketball','Basketball','Sports'),
 ('board-games','Board games','Games'),
 ('book-club','Book club','Learning'),
 ('cooking','Cooking','Food'),
 ('cricket','Cricket','Sports'),
 ('dancing','Dancing','Arts'),
 ('football','Football','Sports'),
 ('hiking','Hiking','Outdoors'),
 ('live-music','Live music','Music'),
 ('photography','Photography','Arts'),
 ('religious-discussions','Religious discussions','Community'),
 ('singing','Singing','Music'),
 ('swimming','Swimming','Sports'),
 ('walking','Walking','Outdoors'),
 ('yoga','Yoga','Wellness'),
 ('bhajan-keertan','Bhajan and keertan','Community');

CREATE TABLE user_interests (
 id UUID PRIMARY KEY,
 user_id UUID NOT NULL,
 interest_id VARCHAR(60) NOT NULL REFERENCES hobbies(interest_id),
 CONSTRAINT uq_user_interest UNIQUE (user_id,interest_id)
);
CREATE INDEX idx_user_interests_user_id ON user_interests(user_id);

CREATE TABLE profile_outbox_events (
 id UUID PRIMARY KEY,
 topic VARCHAR(120) NOT NULL,
 event_key VARCHAR(100) NOT NULL,
 event_type VARCHAR(100) NOT NULL,
 payload TEXT NOT NULL,
 created_at TIMESTAMPTZ NOT NULL,
 published_at TIMESTAMPTZ
);
CREATE INDEX idx_profile_outbox_pending ON profile_outbox_events(created_at) WHERE published_at IS NULL;
