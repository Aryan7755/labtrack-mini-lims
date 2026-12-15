CREATE TABLE sample_status_history (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  sample_id BIGINT NOT NULL,
  from_status VARCHAR(20),
  to_status VARCHAR(20) NOT NULL,
  changed_by BIGINT NOT NULL,
  changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  reason VARCHAR(255),
  FOREIGN KEY (sample_id) REFERENCES samples(id),
  FOREIGN KEY (changed_by) REFERENCES users(id)
);
