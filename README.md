# Smart Exam Seating System

A Java OOP university project that automatically arranges students' seats in
examination halls. Students taking the same paper are seated apart
(left/right/front/back, optionally diagonals too) to reduce cheating. The
system manages multiple halls, assigns seats efficiently, and produces
organized seating plans that can be printed or saved to a file.

**Live demo:** https://smart-exam-seating-system.proumiiseo.workers.dev — the full system running in the browser, no install needed.

## Features

Core:
- Add students (roll number, name, subject/paper, department)
- Add invigilators and create exam halls (rows x columns)
- Generate a seating plan with a greedy + backtracking algorithm
- Print the seating grid in the console
- Search by roll number: "your seat is Row 2, Col 3"
- Validate the plan after generating (re-checks every seat, reports violations)
- Save the seating chart to a .txt file (notice-board format)
- Import students from a CSV file (`students.csv`, header
  `rollNo,name,subject,department`)

Extras:
- Strictness level: 4-direction (up/down/left/right) or 8-direction (diagonals too)
- Multiple halls: when hall 1 fills, overflow students go to hall 2, and so on
- Invigilator auto-assignment: one invigilator per hall, round-robin
- Seed-based shuffle: the same seed gives the same plan, a different seed
  gives a different plan
- Optional same-department separation rule
- Feasibility check: warns clearly when one subject has more students than
  can ever be seated apart under the active rules
- Stats: per-subject counts, per-hall occupancy, violations count

## How to compile and run

Requirements: JDK 17 or newer.

```bash
./compile.sh
./run.sh
```

Or manually:

```bash
javac -d out $(find src -name "*.java")
java -cp out seating.Main
```

## Menu

```
1.  Add student
2.  Add invigilator
3.  Create exam hall
4.  Import students from CSV
5.  Generate seating plan
6.  Print seating chart
7.  Search by roll number
8.  Validate plan
9.  Save chart to file
10. Show stats
11. Load demo data
0.  Exit
```

When generating a plan (option 5) the program asks for the strictness
level (4 or 8), whether same-department separation should also apply,
and a seed for the shuffle.

Demo data (option 11): 20 students (9 OOP, 5 DSA, 6 MTH) in one hall
(Hall A, 4 rows x 5 cols) with 2 invigilators. The same data is in
`students.csv` for testing the CSV import.

## How the algorithm works

1. Feasibility pre-check: for 4-direction rules, one subject can have at
   most about half the seats (chessboard colouring); for 8-direction
   rules, at most about a quarter (kings on a board). If a subject
   exceeds that bound, the program warns clearly and still attempts the
   plan; if no arrangement exists it throws SeatingImpossibleException.
2. Students are grouped by subject and shuffled inside each group with
   `java.util.Random(seed)`.
3. Seats are filled row by row. At each seat the planner tries students
   from the largest remaining subject group first, and only students
   that satisfy every active rule at that seat.
4. If no student fits a seat, the planner backtracks (depth-first
   search): it changes earlier seats and tries again. A node budget
   stops the search from running forever on impossible inputs.
5. After generating, validation re-checks every occupied seat against
   every active rule and reports any violation.

## Classes (all in package `seating`)

| Class | Role |
|---|---|
| `Person` | Abstract base class (name, abstract `getRole()`) |
| `Student` | Extends Person (rollNo, subject, department) |
| `Invigilator` | Extends Person (assigned hall) |
| `Subject` | Subject code and name |
| `Seat` | One seat (row, col, occupant) |
| `ExamHall` | `Seat[][]` grid, rows, cols, invigilator |
| `SeatingRule` | Interface: `isValid(Seat, Student, ExamHall)` |
| `NoSameSubjectRule` | 4-direction subject separation |
| `NoSameSubjectDiagonalRule` | 8-direction subject separation |
| `NoSameDepartmentRule` | 4-direction department separation |
| `SeatingPlanner` | Greedy + backtracking algorithm, feasibility check, validation |
| `SeatingException` | Base exception for seating errors |
| `HallCapacityException` | Seats are fewer than students |
| `SeatingImpossibleException` | No valid arrangement under the rules |
| `Main` | Console menu, CSV import, file save, demo data |

## Viva pillars mapping

- **Abstraction:** `Person` is an abstract class (common state and the
  abstract `getRole()` method) and `SeatingRule` is an interface that
  hides each rule's internal logic behind one `isValid()` method.
- **Inheritance:** `Student` and `Invigilator` extend `Person` and reuse
  its name handling; `HallCapacityException` and
  `SeatingImpossibleException` extend `SeatingException`.
- **Polymorphism:** the planner calls one method, `rule.isValid()`, and
  each rule object behaves differently. A new rule can be added without
  changing the planner at all.
- **Encapsulation:** a `Seat` occupant can only be set through
  `assign()` (and removed through `clear()`); fields are private with
  getters.
- **2D array:** `ExamHall` stores its seats as `Seat[][]`, and the
  planner fills the grid row by row.
- **Custom exceptions:** `SeatingException` and its two subclasses
  report capacity problems and impossible arrangements with clear
  messages instead of crashing.

## Notes

- All demo names are generic samples (Student-01, Invigilator-01).
  No real names and no university name appear anywhere.
- The demo data cannot satisfy 8-direction rules: 9 OOP students need
  9 apart seats but a 4x5 hall only allows 6 under 8-direction rules,
  so the program warns and reports the plan as impossible. That is the
  correct behaviour, not a bug.
