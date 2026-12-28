CREATE TABLE opportunity_application
(
    id                 UUID PRIMARY KEY,
    opportunity_id     UUID        NOT NULL REFERENCES opportunity (id),
    creator_profile_id UUID        NOT NULL REFERENCES profile (id),
    message            TEXT        NOT NULL,
    status             VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED')),
    created_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    UNIQUE (opportunity_id, creator_profile_id)
);