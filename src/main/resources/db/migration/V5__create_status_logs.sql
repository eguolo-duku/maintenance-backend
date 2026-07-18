CREATE TABLE status_logs (
    id          BIGSERIAL PRIMARY KEY,
    request_id  BIGINT         NOT NULL REFERENCES service_requests(id),
    changed_by  BIGINT         NOT NULL REFERENCES users(id),
    old_status  request_status,
    new_status  request_status NOT NULL,
    comment     TEXT,
    changed_at  TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_status_logs_request ON status_logs(request_id);
