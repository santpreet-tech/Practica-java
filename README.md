# Research Poster Evaluation Portal (JAVA-P065)

Desktop Java Swing + JDBC application built for **CA-4 Final Project Evaluation + Viva** by **Santpreet Singh**.

## Features
1. Register student research posters with unique submission IDs, titles, categories, and 1–3 authors atomically in one JDBC transaction.
2. Maintain evaluator profiles and view predefined weighted scoring criteria (total weight = 100%).
3. Assign posters to evaluators while preventing duplicate assignments.
4. Enter criterion-wise scores with live weighted total preview and strict mark validation.
5. Generate Ranked Results, Evaluator Summaries, and Pending Review Reports with CSV export.

## Weighted Score Formula
For a single evaluation assignment across criteria $c_1, \dots, c_n$:

$$\text{Weighted Score} = \sum_{i=1}^{n} \left( \frac{\text{marks}_i}{\text{max\_marks}_i} \times \text{weight}_i \right)$$

A poster's **Final Score** is the average of the weighted scores of all its `DONE` assignments.

## Project Structure
```text
src/
├── app/         Main.java (SwingUtilities.invokeLater + startup DB check)
├── model/       Status, Author, Poster, Evaluator, Criterion, Assignment, Score, report records
├── exception/   DuplicateRecordException, DuplicateSubmissionException,
│                DuplicateAssignmentException, InvalidScoreException,
│                RecordNotFoundException, DataAccessException
├── util/        DBConnection, UiUtil
├── dao/         PosterDAO, EvaluatorDAO, CriterionDAO, AssignmentDAO, ScoreDAO
├── service/     PosterService, EvaluatorService, EvaluationService, ReportService
└── ui/          BasePanel, MainFrame, DashboardPanel, PosterPanel,
                 EvaluatorPanel, AssignmentPanel, ScorePanel, ReportPanel
sql/             schema.sql, sample_data.sql, setup.sql, reports.sql
lib/             Place mysql-connector-j-*.jar here
```

## Requirement-to-Class Mapping

| Functional Requirement | Primary Classes |
|---|---|
| Register posters & 1–3 authors | `Poster`, `Author`, `PosterDAO`, `PosterService`, `PosterPanel`, `DuplicateSubmissionException` |
| Maintain evaluators & criteria | `Evaluator`, `Criterion`, `EvaluatorDAO`, `CriterionDAO`, `EvaluatorService`, `EvaluatorPanel` |
| Assign & prevent duplicates | `Assignment`, `Status`, `AssignmentDAO`, `EvaluationService`, `AssignmentPanel`, `DuplicateAssignmentException`, `RecordNotFoundException` |
| Score entry & weighted score | `Score`, `ScoreDAO`, `EvaluationService`, `ScorePanel`, `InvalidScoreException` |
| Ranked, evaluator & pending reports | `RankedPosterRow`, `EvaluatorSummaryRow`, `PendingReviewRow`, `ReportService`, `ReportPanel`, `DashboardPanel` |

## Setup & How to Run
1. **Create the MySQL database** by running `sql/setup.sql` in MySQL Workbench or `mysql` CLI:
   ```sql
   SOURCE sql/setup.sql;
   ```
2. **Add MySQL Connector/J**: download `mysql-connector-j-8.x.x.jar` (or `9.x.x.jar`) and place it in `lib/`.
3. **Configure `db.properties`** in the project root with your MySQL URL, username, and password (or set `DB_URL`, `DB_USER`, `DB_PASSWORD` environment variables).
4. **Compile & Run** from Windows Command Prompt:
   ```bat
   run.bat
   ```
   Or manually:
   ```bat
   mkdir out
   javac -d out -sourcepath src src\app\Main.java
   java -cp "out;lib/*" app.Main
   ```
