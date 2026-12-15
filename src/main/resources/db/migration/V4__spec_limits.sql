CREATE TABLE spec_limits (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  test_def_id BIGINT NOT NULL,
  material VARCHAR(100) NOT NULL,
  min_value DECIMAL(12,4) NULL,
  max_value DECIMAL(12,4) NULL,
  rule_script TEXT NULL,
  UNIQUE (test_def_id, material),
  FOREIGN KEY (test_def_id) REFERENCES test_definitions(id)
);
