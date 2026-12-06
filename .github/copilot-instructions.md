# Project Architecture & Coding Rules (FlowTrack API)

## 1. Tech Stack & Conventions
- **Backend:** Java (Spring Boot 3.x), Spring Web, Spring Data JPA, MySQL, Lombok, Jakarta Validation.
- **Package Structure:** Strictly separate into `controller`, `service`, `repository`, `entity`, `dto` (request/response), and `exception`.
- **Naming:** Use English for all classes, variables, database tables/columns, and API endpoints.

## 2. API Design (Web + Future Android Client Ready)
- All endpoints must start with `/api/v1/...` and return pure JSON wrapped in a standard `ApiResponse<T>` (`success`, `message`, `data`, `timestamp`).
- Enable global CORS (`@CrossOrigin(origins = "*")`) so both the static Web frontend and future Android Retrofit client can call APIs without issues.
- **Zero Business Logic in Frontend:** All calculations (wages, schedule conflicts, day-off impact, cash-flow pressure, goal delay) MUST reside in the Spring Boot `service` layer.

## 3. Core Domain Rules (6 Features)
1. **Jobs & Shifts (`Job`, `WorkShift`):** Support multiple jobs with different pay rules (hourly rate, night/holiday multiplier, fixed shift pay, tips/allowance). Distinguish between `PLANNED` shifts (expected income) and `COMPLETED` shifts (actual earned income).
2. **Study & Exam Schedule (`StudySchedule`):** Store weekly recurring classes and high-priority `EXAM` dates. Block or warn when creating a `WorkShift` overlapping with classes or exams.
3. **Day-Off What-If Simulator:** Calculate the dual impact of taking a day off: `lostWages` (from canceled shifts) + `estimatedActivityCost` (e.g., hanging out) = `totalFinancialImpact`.
4. **Expenses & Cash-Flow Pressure (`Expense`):** Categorize daily expenses (Food, Transport, Shopping, Entertainment, Bills). Compute real-time cash-flow pressure based ONLY on `COMPLETED` shift earnings (earned-wage cap) vs total spending.
5. **Savings Goals (`SavingsGoal`):** Track target amount, target date, and purpose. Dynamically recalculate `projectedCompletionDate` and `delayDays` whenever income drops or spending exceeds budget.
6. **Monthly Comparison (`MonthlySummary`):** Compare current month's total hours, income, expenses, and savings rate (% increase/decrease) against previous months.