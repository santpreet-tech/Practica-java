-- One-paste database reset and seed script for poster_eval (JAVA-P065)
DROP DATABASE IF EXISTS poster_eval;
CREATE DATABASE poster_eval;
USE poster_eval;

CREATE TABLE poster (
    submission_id VARCHAR(20) PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    category VARCHAR(100) NOT NULL
);

CREATE TABLE author (
    author_id INT AUTO_INCREMENT PRIMARY KEY,
    submission_id VARCHAR(20) NOT NULL,
    name VARCHAR(120) NOT NULL,
    roll_no VARCHAR(40) NOT NULL,
    CONSTRAINT fk_author_poster
        FOREIGN KEY (submission_id) REFERENCES poster(submission_id)
        ON DELETE CASCADE
);

CREATE TABLE evaluator (
    evaluator_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    department VARCHAR(120) NOT NULL
);

CREATE TABLE criterion (
    criterion_id INT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    max_marks INT NOT NULL,
    weight DOUBLE NOT NULL
);

CREATE TABLE assignment (
    assignment_id INT AUTO_INCREMENT PRIMARY KEY,
    submission_id VARCHAR(20) NOT NULL,
    evaluator_id VARCHAR(20) NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    CONSTRAINT uq_poster_evaluator UNIQUE (submission_id, evaluator_id),
    CONSTRAINT fk_assign_poster
        FOREIGN KEY (submission_id) REFERENCES poster(submission_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_assign_evaluator
        FOREIGN KEY (evaluator_id) REFERENCES evaluator(evaluator_id)
        ON DELETE CASCADE
);

CREATE TABLE score (
    assignment_id INT NOT NULL,
    criterion_id INT NOT NULL,
    marks DOUBLE NOT NULL,
    PRIMARY KEY (assignment_id, criterion_id),
    CONSTRAINT fk_score_assignment
        FOREIGN KEY (assignment_id) REFERENCES assignment(assignment_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_score_criterion
        FOREIGN KEY (criterion_id) REFERENCES criterion(criterion_id)
        ON DELETE CASCADE
);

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
(1, 1, 9.0),
(1, 2, 18.0),
(1, 3, 9.0),
(1, 4, 8.0),
(2, 1, 8.0),
(2, 2, 17.0),
(2, 3, 8.5),
(2, 4, 9.0),
(3, 1, 8.0),
(3, 2, 16.0),
(3, 3, 8.0),
(3, 4, 8.0),
(4, 1, 9.5),
(4, 2, 19.0),
(4, 3, 9.0),
(4, 4, 9.0);
