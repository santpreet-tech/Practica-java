-- Sample data for Research Poster Evaluation Portal (JAVA-P065)
USE poster_eval;

INSERT INTO criterion (criterion_id, name, max_marks, weight) VALUES
(1, 'Originality', 10, 25),
(2, 'Research Methodology', 20, 30),
(3, 'Presentation & Design', 10, 25),
(4, 'Q&A / Clarity', 10, 20);

INSERT INTO evaluator (evaluator_id, name, department) VALUES
('E01', 'Dr. Anita Sharma', 'Computer Science'),
('E02', 'Dr. Rahul Verma', 'Electronics'),
('E03', 'Prof. Neha Gill', 'Mechanical');

INSERT INTO poster (submission_id, title, category) VALUES
('P001', 'AI-Driven Crop Disease Detection', 'Artificial Intelligence'),
('P002', 'Low-Power IoT Smart Grid Sensor', 'IoT & Embedded Systems'),
('P003', 'Federated Learning for Medical Imaging', 'Machine Learning'),
('P004', 'Autonomous Warehouse Rover Navigation', 'Robotics');

INSERT INTO author (submission_id, name, roll_no) VALUES
('P001', 'Santpreet Singh', '22BCS101'),
('P001', 'Riya Mehta', '22BCS104'),
('P002', 'Arjun Nair', '22BEC208'),
('P003', 'Kabir Malhotra', '22BCS115'),
('P003', 'Simran Kaur', '22BCS119'),
('P004', 'Devansh Patel', '22BME302');

INSERT INTO assignment (assignment_id, submission_id, evaluator_id, status) VALUES
(1, 'P001', 'E01', 'DONE'),
(2, 'P001', 'E02', 'DONE'),
(3, 'P002', 'E02', 'DONE'),
(4, 'P003', 'E01', 'DONE'),
(5, 'P004', 'E03', 'PENDING'),
(6, 'P002', 'E01', 'PENDING');

INSERT INTO score (assignment_id, criterion_id, marks) VALUES
-- Assignment 1 (P001 by E01): 9/10*25 + 18/20*30 + 9/10*25 + 8/10*20 = 88.00
(1, 1, 9.0),
(1, 2, 18.0),
(1, 3, 9.0),
(1, 4, 8.0),
-- Assignment 2 (P001 by E02): 8/10*25 + 17/20*30 + 8.5/10*25 + 9/10*20 = 84.75
(2, 1, 8.0),
(2, 2, 17.0),
(2, 3, 8.5),
(2, 4, 9.0),
-- Assignment 3 (P002 by E02): 8/10*25 + 16/20*30 + 8/10*25 + 8/10*20 = 80.00
(3, 1, 8.0),
(3, 2, 16.0),
(3, 3, 8.0),
(3, 4, 8.0),
-- Assignment 4 (P003 by E01): 9.5/10*25 + 19/20*30 + 9/10*25 + 9/10*20 = 92.75
(4, 1, 9.5),
(4, 2, 19.0),
(4, 3, 9.0),
(4, 4, 9.0);
