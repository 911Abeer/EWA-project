USE placement_drive;

-- 1. Company-wise shortlist (change 1 to the required company ID)
SELECT s.id, s.name, s.cgpa, sh.eligible, sh.matched_skills
FROM shortlists sh
JOIN students s ON s.id = sh.student_id
WHERE sh.company_id = 1
ORDER BY sh.eligible DESC, s.cgpa DESC, s.name ASC;

-- 2. Student-wise eligible companies (change 101 to the required student ID)
SELECT c.id, c.name, c.minimum_cgpa, sh.matched_skills
FROM shortlists sh
JOIN companies c ON c.id = sh.company_id
WHERE sh.student_id = 101 AND sh.eligible = TRUE
ORDER BY c.name;

-- 3. Eligible/rejected counts for every company
SELECT c.name,
       COUNT(*) AS total_applicants,
       SUM(sh.eligible = TRUE) AS eligible_count,
       SUM(sh.eligible = FALSE) AS rejected_count
FROM shortlists sh
JOIN companies c ON c.id = sh.company_id
GROUP BY c.id, c.name
ORDER BY c.name;
