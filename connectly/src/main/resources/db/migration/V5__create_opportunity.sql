CREATE TABLE opportunity
(
    id UUID PRIMARY KEY,
    company_profile_id UUID NOT NULL REFERENCES profile (id),
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(200),
    compensation VARCHAR(200),
    deadline DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN'
CHECK ( status IN ('OPEN', 'CLOSED')),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE INDEX idx_opportunity_company ON opportunity (company_profile_id);
