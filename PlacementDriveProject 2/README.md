# University Placement Drive Processing System

**Minor Project – Enterprise Web Applications (CSL273)**  
**Selected problem:** Problem Statement 1 from the supplied project guideline PDF.

A console-based Java application that stores student/company data in MySQL, checks placement eligibility, processes companies concurrently, and generates shortlist reports.

## 1. Technology

- Java 17 or later
- Maven
- MySQL 8.x
- JDBC with `PreparedStatement`
- Spring Core (`AnnotationConfigApplicationContext`, component scanning and constructor-based dependency injection)

This is intentionally **not** a Spring Boot, web, Hibernate or frontend application.

## 2. Project structure

```text
PlacementDriveProject/
├── pom.xml
├── README.md
├── sql/
│   ├── placement_drive.sql
│   └── report_queries.sql
├── docs/
│   ├── design-note.md
│   └── sample-console-output.txt
└── src/main/
    ├── java/com/placement/
    │   ├── Main.java
    │   ├── config/AppConfig.java
    │   ├── model/ (Student, Company, ShortlistResult)
    │   ├── repository/ (repository interfaces and JDBC implementations)
    │   ├── service/ (placement and notification services)
    │   └── util/StudentComparators.java
    └── resources/application.properties
```

## 3. Database setup

1. Start MySQL Server.
2. Open MySQL Workbench or the MySQL command line.
3. Run the complete file `sql/placement_drive.sql`.
4. Open `src/main/resources/application.properties` and update `db.username` and `db.password` for your local MySQL account. Keep the database name `placement_drive`, or update the URL if you choose another name.

Example:

```properties
db.url=jdbc:mysql://localhost:3306/placement_drive?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=root
db.password=your_actual_password
```

Do not submit your real database password in a public repository.

## 4. Run in VS Code

1. Install JDK 17+, the **Extension Pack for Java**, and Maven (or use the Maven wrapper supplied by your college environment).
2. Open the `PlacementDriveProject` folder in VS Code.
3. Confirm MySQL is running and the database script has been executed.
4. Open `application.properties` and set your local password.
5. Open the VS Code terminal in the project folder and run:

```bash
mvn clean compile
mvn exec:java
```

The first Maven run downloads the dependencies, so an internet connection may be required. Alternatively, run `com.placement.Main` from the Java project explorer after Maven has resolved dependencies.

## 5. First run and menu

If both the student and company tables are empty, the application inserts five sample students and three sample companies. It then displays a menu:

1. Add student
2. Add company
3. View students and companies
4. Run concurrent shortlisting
5. Company-wise shortlist report
6. Student-wise eligible companies
0. Exit

Run option **4** before requesting the reports. The sample IDs are students `101`–`105` and companies `1`–`3`.

## 6. Eligibility rule used

A student is marked **ELIGIBLE** for a company only when both conditions are true:

- Student CGPA is greater than or equal to the company's minimum CGPA.
- Student has **all** skills required by that company.

Matched skills are displayed in the report. This is a deliberately clear rule that is easy to explain and modify during viva.

## 7. Important implementation notes

- `Student.skills` and `Company.requiredSkills` use `Set<String>` to avoid duplicate skills.
- `List` stores students, companies and shortlist results in display/orderable form.
- A `Map<String, List<ShortlistResult>>` collects each company's results; it is a `ConcurrentHashMap` because worker tasks write to it concurrently.
- A fixed thread pool starts one task per company (up to three at a time). All tasks read the same immutable student snapshot. Each company writes its own shortlist rows.
- JDBC statements use `PreparedStatement`. Student + skill writes, company + required-skill writes, and replacement of a company's shortlist are each wrapped in a database transaction.
- `NotificationService` has two implementations: `ConsoleNotification` and `EmailSimulationNotification`. Spring injects `ConsoleNotification` using `@Qualifier`; the email implementation is a simulation and does not send real email.
- `StudentComparators.BY_CGPA` sorts by CGPA descending, then name ascending. `BY_MATCHED_SKILLS` sorts by matched-skill count descending, then CGPA descending, then name ascending.

## 8. Submission checklist

- [ ] Source code folder
- [ ] `sql/placement_drive.sql` and `sql/report_queries.sql`
- [ ] This README with your actual database setup details
- [ ] `docs/design-note.md` (short design note)
- [ ] At least two screenshots/console outputs from your own successful run
- [ ] Be ready to explain each model, collection, worker thread, SQL query and Spring dependency

**Important:** The sample output in `docs/sample-console-output.txt` is illustrative. Run the project on your own machine and capture genuine screenshots for your submission. Also read and practise explaining the code before your viva.
