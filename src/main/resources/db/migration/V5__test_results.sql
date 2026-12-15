CREATE TABLE test_results (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  sample_id BIGINT NOT NULL,
  test_def_id BIGINT NOT NULL,
  result_value DECIMAL(12,4) NOT NULL,
  outcome ENUM('PENDING','PASS','FAIL') NOT NULL DEFAULT 'PENDING',
  entered_by BIGINT NOT NULL,
  entered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (sample_id, test_def_id),
  FOREIGN KEY (sample_id) REFERENCES samples(id),
  FOREIGN KEY (test_def_id) REFERENCES test_definitions(id),
  FOREIGN KEY (entered_by) REFERENCES users(id)
);
