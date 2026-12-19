-- Schema for Research Poster Evaluation Portal (JAVA-P065)
CREATE DATABASE IF NOT EXISTS poster_eval;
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
