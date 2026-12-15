INSERT INTO users (username, password_hash, full_name, role) VALUES
('analyst1','CHANGE_ME','Anita Analyst','ANALYST'),
('reviewer1','CHANGE_ME','Ravi Reviewer','REVIEWER'),
('approver1','CHANGE_ME','Asha Approver','APPROVER'),
('admin1','CHANGE_ME','Admin User','ADMIN');
INSERT INTO test_definitions (name, unit, method) VALUES
('pH','pH','USP <791>'),
('Assay','%','HPLC'),
('Moisture','%','KF Titration'),
('Dissolution','%','USP <711>'),
('Impurity A','%','HPLC');
INSERT INTO spec_limits (test_def_id, material, min_value, max_value) VALUES
(1,'Paracetamol',5.5,7.0),
(2,'Paracetamol',98.0,101.0),
(3,'Paracetamol',NULL,0.5),
(4,'Paracetamol',80.0,NULL),
(5,'Paracetamol',NULL,0.2);
