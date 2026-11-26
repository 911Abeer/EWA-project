# Design Note – University Placement Drive Processing System

## 1. Architecture and class responsibilities

The project uses a simple layered design:

```text
Main (console menu)
       |
       v
PlacementService  <---- NotificationService interface
       |                         |                 |
       |                  ConsoleNotification  EmailSimulationNotification
       |
       +---- StudentRepository ---- JdbcStudentRepository
       +---- CompanyRepository ---- JdbcCompanyRepository
       +---- ShortlistRepository -- JdbcShortlistRepository
                                      |
                                      v
                                    MySQL
```

- `Student`: student ID, name, CGPA and a set of skills.
- `Company`: company ID, name, minimum CGPA and required skills.
- `ShortlistResult`: one student's result for one company, including eligibility and matched skills.
- `PlacementService`: checks eligibility, starts worker tasks, stores results and prepares reports.
- Repository interfaces separate business logic from database implementation. JDBC classes perform database operations.
- `AppConfig`: creates the Spring application context, scans components and provides the JDBC `DataSource`.
- `Main`: displays the console menu and accepts user input.

## 2. Database schema

| Table | Purpose |
|---|---|
| `students` | Student ID, name and CGPA |
| `student_skills` | One row per skill belonging to a student |
| `companies` | Company ID, name and minimum CGPA |
| `company_required_skills` | One row per skill required by a company |
| `shortlists` | Eligibility and matched skills for each student-company pair |

The `shortlists` table has a unique constraint on `(student_id, company_id)` so the same student-company pair cannot be stored twice. Foreign keys maintain valid relationships.

## 3. Collection choices

1. **Set<String>** – stores skills because duplicate skills should not be counted more than once.
2. **List<Student> / List<Company>** – stores ordered records and makes it easy to loop, sort and display them.
3. **ConcurrentHashMap<String, List<ShortlistResult>>** – stores results by company name while different worker tasks finish concurrently. A concurrent map protects concurrent writes to the map.

## 4. Multithreading design

`PlacementService` reads the registered students once and creates an immutable list snapshot using `List.copyOf`. It then submits one task for each company to a fixed thread pool. Each task checks every student against that company's minimum CGPA and required skills, then saves that company's results. Tasks only read the shared student snapshot; each task writes to a different company's shortlist records. The main thread waits for every `Future` to finish before printing the final report.

This models concurrent company processing without allowing worker threads to modify the shared student list. The pool uses at most three worker threads.

## 5. Spring dependency injection

`AppConfig` uses `@Configuration`, `@ComponentScan` and `@PropertySource`. Spring creates repository and service objects and injects repository interfaces into `PlacementService` through its constructor. `NotificationService` has two implementations: `ConsoleNotification` and `EmailSimulationNotification`. The constructor uses `@Qualifier("consoleNotification")` to select the console implementation. The second implementation can be selected by changing the qualifier to `emailSimulationNotification`.

## 6. JDBC and transaction handling

All values supplied to SQL are passed through `PreparedStatement` parameters. Saving a student and their skills, saving a company and its required skills, and replacing all shortlist rows for a company are multi-step operations. Each operation disables auto-commit, commits after all steps succeed, and rolls back if an exception occurs.

## 7. Comparators

- `BY_CGPA`: CGPA descending; if CGPA is equal, student name ascending.
- `BY_MATCHED_SKILLS`: matched skill count descending; then CGPA descending; then name ascending.

## 8. Failed/exceptional test case

**Test:** Add a student with CGPA `6.5` and test eligibility for a company whose minimum CGPA is `7.0`, even if the student has every required skill.

**Expected result:** The student is marked `REJECTED`, because both conditions (minimum CGPA and all required skills) must be satisfied. The program should continue running and include the rejected result in the company-wise report.
