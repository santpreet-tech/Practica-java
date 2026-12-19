-- Plain SQL JOIN queries for the three application reports
USE poster_eval;

-- 1. Ranked Poster Results (only posters with at least one DONE assignment)
SELECT
    p.submission_id,
    p.title,
    p.category,
    ROUND(AVG(aw.weighted_score), 2) AS final_score,
    COUNT(aw.assignment_id) AS review_count
FROM poster p
JOIN (
    SELECT
        a.assignment_id,
        a.submission_id,
        SUM((s.marks / c.max_marks) * c.weight) AS weighted_score
    FROM assignment a
    JOIN score s ON a.assignment_id = s.assignment_id
    JOIN criterion c ON s.criterion_id = c.criterion_id
    WHERE a.status = 'DONE'
    GROUP BY a.assignment_id, a.submission_id
) aw ON p.submission_id = aw.submission_id
GROUP BY p.submission_id, p.title, p.category
ORDER BY final_score DESC, p.title ASC;

-- 2. Evaluator-wise Assessment Summary
SELECT
    e.evaluator_id,
    e.name AS evaluator_name,
    e.department,
    COUNT(a.assignment_id) AS assigned_count,
    SUM(CASE WHEN a.status = 'DONE' THEN 1 ELSE 0 END) AS completed_count,
    SUM(CASE WHEN a.status = 'PENDING' THEN 1 ELSE 0 END) AS pending_count,
    ROUND(AVG(aw.weighted_score), 2) AS average_score
FROM evaluator e
LEFT JOIN assignment a ON e.evaluator_id = a.evaluator_id
LEFT JOIN (
    SELECT
        s.assignment_id,
        SUM((s.marks / c.max_marks) * c.weight) AS weighted_score
    FROM score s
    JOIN criterion c ON s.criterion_id = c.criterion_id
    GROUP BY s.assignment_id
) aw ON a.assignment_id = aw.assignment_id AND a.status = 'DONE'
GROUP BY e.evaluator_id, e.name, e.department
ORDER BY e.name ASC;

-- 3. Pending Review Report
SELECT
    a.assignment_id,
    p.submission_id,
    p.title AS poster_title,
    e.evaluator_id,
    e.name AS evaluator_name
FROM assignment a
JOIN poster p ON a.submission_id = p.submission_id
JOIN evaluator e ON a.evaluator_id = e.evaluator_id
WHERE a.status = 'PENDING'
ORDER BY a.assignment_id ASC;
