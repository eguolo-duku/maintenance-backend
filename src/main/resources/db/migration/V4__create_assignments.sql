CREATE TABLE assignments (
    id          BIGSERIAL PRIMARY KEY,
    request_id  BIGINT    NOT NULL REFERENCES service_requests(id),
    officer_id  BIGINT    NOT NULL REFERENCES users(id),
    assigned_by BIGINT    NOT NULL REFERENCES users(id),
    assigned_at TIMESTAMP NOT NULL DEFAULT NOW(),
    notes       TEXT,
    UNIQUE (request_id)
);

CREATE INDEX idx_assignments_officer ON assignments(officer_id);
