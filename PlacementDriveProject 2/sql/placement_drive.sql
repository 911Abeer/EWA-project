CREATE DATABASE IF NOT EXISTS placement_drive;
USE placement_drive;

CREATE TABLE IF NOT EXISTS students (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    cgpa DECIMAL(4,2) NOT NULL CHECK (cgpa BETWEEN 0 AND 10)
);

CREATE TABLE IF NOT EXISTS student_skills (
    student_id INT NOT NULL,
    skill VARCHAR(60) NOT NULL,
    PRIMARY KEY (student_id, skill),
    CONSTRAINT fk_student_skill FOREIGN KEY (student_id)
        REFERENCES students(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS companies (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    minimum_cgpa DECIMAL(4,2) NOT NULL CHECK (minimum_cgpa BETWEEN 0 AND 10)
);

CREATE TABLE IF NOT EXISTS company_required_skills (
    company_id INT NOT NULL,
    skill VARCHAR(60) NOT NULL,
    PRIMARY KEY (company_id, skill),
    CONSTRAINT fk_company_skill FOREIGN KEY (company_id)
        REFERENCES companies(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS shortlists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    company_id INT NOT NULL,
    eligible BOOLEAN NOT NULL,
    matched_skills VARCHAR(500),
    UNIQUE KEY uq_student_company (student_id, company_id),
    CONSTRAINT fk_shortlist_student FOREIGN KEY (student_id)
        REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_shortlist_company FOREIGN KEY (company_id)
        REFERENCES companies(id) ON DELETE CASCADE
);

-- Optional: view stored shortlist results after running the application.
SELECT c.name AS company, s.name AS student, s.cgpa, sh.eligible, sh.matched_skills
FROM shortlists sh
JOIN companies c ON c.id = sh.company_id
JOIN students s ON s.id = sh.student_id
ORDER BY c.name, sh.eligible DESC, s.cgpa DESC;
