CREATE TYPE request_status   AS ENUM ('PENDING', 'ASSIGNED', 'IN_PROGRESS', 'COMPLETED', 'REJECTED');
CREATE TYPE request_priority AS ENUM ('LOW', 'MEDIUM', 'HIGH', 'URGENT');

CREATE TABLE service_requests (
    id           BIGSERIAL PRIMARY KEY,
    title        VARCHAR(200) NOT NULL,
    description  TEXT         NOT NULL,
    category_id  BIGINT       NOT NULL REFERENCES request_categories(id),
    location     VARCHAR(200) NOT NULL,
    status       request_status   NOT NULL DEFAULT 'PENDING',
    priority     request_priority NOT NULL DEFAULT 'MEDIUM',
    submitter_id BIGINT       NOT NULL REFERENCES users(id),
    evidence_url VARCHAR(500),
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_sr_submitter ON service_requests(submitter_id);
CREATE INDEX idx_sr_status    ON service_requests(status);
CREATE INDEX idx_sr_category  ON service_requests(category_id);
CREATE INDEX idx_sr_created   ON service_requests(created_at DESC);
