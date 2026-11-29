package seating;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Console menu for the Smart Exam Seating System.
 * Run with: java -cp out seating.Main
 */
public class Main {

    private final List<Student> students = new ArrayList<>();
    private final List<Invigilator> invigilators = new ArrayList<>();
    private final List<ExamHall> halls = new ArrayList<>();
    private final Scanner scanner = new Scanner(System.in);

    private boolean planGenerated = false;
    private SeatingPlanner lastPlanner = null;
    private long lastSeed = 0;

    public static void main(String[] args) {
        new Main().run();
    }

    // ------------------------------------------------------------------
    // Demo data (generic sample names only, no real people)
    // ------------------------------------------------------------------

    public static List<Student> createDemoStudents() {
        Subject oop = new Subject("OOP", "Object Oriented Programming");
        Subject dsa = new Subject("DSA", "Data Structures and Algorithms");
        Subject mth = new Subject("MTH", "Discrete Mathematics");
        String[] departments = {"CS", "SE", "IT"};
        List<Student> list = new ArrayList<>();
        int n = 0;
        for (int i = 1; i <= 9; i++) {
            n++;
            list.add(new Student("OOP-" + pad(i), "Student-" + pad(n), oop,
                    departments[(n - 1) % 3]));
        }
        for (int i = 1; i <= 5; i++) {
            n++;
            list.add(new Student("DSA-" + pad(i), "Student-" + pad(n), dsa,
                    departments[(n - 1) % 3]));
        }
        for (int i = 1; i <= 6; i++) {
            n++;
            list.add(new Student("MTH-" + pad(i), "Student-" + pad(n), mth,
                    departments[(n - 1) % 3]));
        }
        return list;
    }

    private static String pad(int i) {
        return (i < 10) ? "0" + i : String.valueOf(i);
    }

    public static ExamHall createDemoHall() {
        return new ExamHall("Hall A", 4, 5);
    }

    public static List<Invigilator> createDemoInvigilators() {
        List<Invigilator> list = new ArrayList<>();
        list.add(new Invigilator("Invigilator-01"));
        list.add(new Invigilator("Invigilator-02"));
        return list;
    }

    // ------------------------------------------------------------------
    // CSV import (header: rollNo,name,subject,department)
    // ------------------------------------------------------------------

    public static List<Student> importStudentsFromCsv(String path) throws IOException {
        List<Student> imported = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line = reader.readLine();
            if (line == null) {
                return imported;
            }
            if (line.trim().toLowerCase().startsWith("rollno")) {
                line = reader.readLine();
            }
            while (line != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    String[] parts = line.split(",", -1);
                    if (parts.length < 4) {
                        System.out.println("Skipped bad line (needs 4 columns): " + line);
                    } else {
                        String rollNo = parts[0].trim();
                        String name = parts[1].trim();
                        String subjectCode = parts[2].trim();
                        String department = parts[3].trim();
                        imported.add(new Student(rollNo, name,
                                new Subject(subjectCode, subjectCode), department));
                    }
                }
                line = reader.readLine();
            }
        }
        return imported;
    }

    // ------------------------------------------------------------------
    // Printing and saving
    // ------------------------------------------------------------------

    public static void printChart(List<ExamHall> halls) {
        for (ExamHall hall : halls) {
            System.out.println();
            System.out.println("Hall: " + hall.getName()
                    + " (" + hall.getRows() + " rows x " + hall.getCols() + " cols)"
                    + " - Invigilator: "
                    + (hall.getInvigilator() == null
                            ? "None" : hall.getInvigilator().getName()));
            System.out.print("        ");
            for (int c = 1; c <= hall.getCols(); c++) {
                System.out.printf("%-10s", "Col " + c);
            }
            System.out.println();
            for (int r = 1; r <= hall.getRows(); r++) {
                System.out.printf("Row %-3d", r);
                for (int c = 1; c <= hall.getCols(); c++) {
                    Seat seat = hall.getSeat(r, c);
                    String label = seat.isOccupied()
                            ? seat.getOccupant().getRollNo() : "----";
                    System.out.printf("%-10s", label);
                }
                System.out.println();
            }
        }
        System.out.println();
    }

    public static void saveChartToFile(List<ExamHall> halls, String filename)
            throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            writer.write("SMART EXAM SEATING SYSTEM - SEATING CHART");
            writer.newLine();
            writer.write("==========================================");
            writer.newLine();
            for (ExamHall hall : halls) {
                writer.newLine();
                writer.write("Hall: " + hall.getName()
                        + " (" + hall.getRows() + " rows x " + hall.getCols() + " cols)");
                writer.newLine();
                writer.write("Invigilator: "
                        + (hall.getInvigilator() == null
                                ? "None" : hall.getInvigilator().getName()));
                writer.newLine();
                writer.write("------------------------------------------");
                writer.newLine();
                writer.write("        ");
                for (int c = 1; c <= hall.getCols(); c++) {
                    writer.write(String.format("%-10s", "Col " + c));
                }
                writer.newLine();
                for (int r = 1; r <= hall.getRows(); r++) {
                    writer.write(String.format("Row %-3d", r));
                    for (int c = 1; c <= hall.getCols(); c++) {
                        Seat seat = hall.getSeat(r, c);
                        String label = seat.isOccupied()
                                ? seat.getOccupant().getRollNo() : "----";
                        writer.write(String.format("%-10s", label));
                    }
                    writer.newLine();
                }
                writer.write("------------------------------------------");
                writer.newLine();
                writer.write("Seat list (roll number - seat):");
                writer.newLine();
                for (int r = 1; r <= hall.getRows(); r++) {
                    for (int c = 1; c <= hall.getCols(); c++) {
                        Seat seat = hall.getSeat(r, c);
                        if (seat.isOccupied()) {
                            writer.write(seat.getOccupant().getRollNo()
                                    + " - Row " + r + ", Col " + c
                                    + " (" + seat.getOccupant().getName() + ")");
                            writer.newLine();
                        }
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Menu
    // ------------------------------------------------------------------

    private void run() {
        System.out.println("==========================================");
        System.out.println("  SMART EXAM SEATING SYSTEM");
        System.out.println("  Automatic exam hall seating plans");
        System.out.println("==========================================");
        while (true) {
            printMenu();
            String choice = readLine("Enter your choice: ").trim();
            try {
                switch (choice) {
                    case "1":
                        addStudent();
                        break;
                    case "2":
                        addInvigilator();
                        break;
                    case "3":
                        createHall();
                        break;
                    case "4":
                        importCsv();
                        break;
                    case "5":
                        generatePlan();
                        break;
                    case "6":
                        printChartOption();
                        break;
                    case "7":
                        searchSeat();
                        break;
                    case "8":
                        validatePlan();
                        break;
                    case "9":
                        saveChart();
                        break;
                    case "10":
                        showStats();
                        break;
                    case "11":
                        loadDemoData();
                        break;
                    case "0":
                        System.out.println("Goodbye.");
                        return;
                    default:
                        System.out.println("Invalid choice. Please enter 0-11.");
                        break;
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("----- Main Menu -----");
        System.out.println("1.  Add student");
        System.out.println("2.  Add invigilator");
        System.out.println("3.  Create exam hall");
        System.out.println("4.  Import students from CSV");
        System.out.println("5.  Generate seating plan");
        System.out.println("6.  Print seating chart");
        System.out.println("7.  Search by roll number");
        System.out.println("8.  Validate plan");
        System.out.println("9.  Save chart to file");
        System.out.println("10. Show stats");
        System.out.println("11. Load demo data");
        System.out.println("0.  Exit");
        System.out.println("Students: " + students.size()
                + " | Invigilators: " + invigilators.size()
                + " | Halls: " + halls.size()
                + " | Plan: " + (planGenerated ? "generated" : "not generated"));
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private int readInt(String prompt) {
        while (true) {
            String text = readLine(prompt).trim();
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private void addStudent() {
        String rollNo = readLine("Roll number: ").trim();
        for (Student s : students) {
            if (s.getRollNo().equalsIgnoreCase(rollNo)) {
                System.out.println("A student with roll number " + rollNo + " already exists.");
                return;
            }
        }
        String name = readLine("Name: ").trim();
        String subjectCode = readLine("Subject code (e.g. OOP): ").trim();
        String subjectName = readLine("Subject name (or press Enter to use the code): ").trim();
        String department = readLine("Department: ").trim();
        students.add(new Student(rollNo, name,
                new Subject(subjectCode, subjectName), department));
        System.out.println("Student " + rollNo + " added.");
        planGenerated = false;
    }

    private void addInvigilator() {
        String name = readLine("Invigilator name: ").trim();
        invigilators.add(new Invigilator(name));
        System.out.println("Invigilator " + name + " added.");
    }

    private void createHall() {
        String name = readLine("Hall name (e.g. Hall A): ").trim();
        int rows = readInt("Number of rows: ");
        int cols = readInt("Number of columns: ");
        halls.add(new ExamHall(name, rows, cols));
        System.out.println("Hall " + name + " created (" + rows + " x " + cols
                + " = " + (rows * cols) + " seats).");
        planGenerated = false;
    }

    private void importCsv() {
        String path = readLine("CSV file path (default students.csv): ").trim();
        if (path.isEmpty()) {
            path = "students.csv";
        }
        try {
            List<Student> imported = importStudentsFromCsv(path);
            int added = 0;
            for (Student s : imported) {
                boolean exists = false;
                for (Student old : students) {
                    if (old.getRollNo().equalsIgnoreCase(s.getRollNo())) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    students.add(s);
                    added++;
                }
            }
            System.out.println("Imported " + added + " new students from " + path
                    + " (" + imported.size() + " rows read).");
            if (added > 0) {
                planGenerated = false;
            }
        } catch (IOException e) {
            System.out.println("Could not read file: " + e.getMessage());
        }
    }

    private void generatePlan() {
        if (students.isEmpty()) {
            System.out.println("No students yet. Add students, import a CSV, or load demo data (11).");
            return;
        }
        if (halls.isEmpty()) {
            System.out.println("No halls yet. Create a hall first (3) or load demo data (11).");
            return;
        }
        int strictness = readInt("Strictness level - 4 (up/down/left/right) or 8 (diagonals too): ");
        while (strictness != 4 && strictness != 8) {
            System.out.println("Please enter 4 or 8.");
            strictness = readInt("Strictness level - 4 or 8: ");
        }
        String deptAnswer = readLine("Also separate same-department students? (y/n): ")
                .trim().toLowerCase();
        boolean useDeptRule = deptAnswer.equals("y") || deptAnswer.equals("yes");
        String seedText = readLine("Seed for shuffle (number, or press Enter for random): ").trim();
        long seed;
        if (seedText.isEmpty()) {
            seed = System.currentTimeMillis();
        } else {
            try {
                seed = Long.parseLong(seedText);
            } catch (NumberFormatException e) {
                System.out.println("Invalid seed, using a random seed.");
                seed = System.currentTimeMillis();
            }
        }

        List<SeatingRule> rules = new ArrayList<>();
        if (strictness == 8) {
            rules.add(new NoSameSubjectDiagonalRule());
        } else {
            rules.add(new NoSameSubjectRule());
        }
        if (useDeptRule) {
            rules.add(new NoSameDepartmentRule());
        }

        SeatingPlanner planner = new SeatingPlanner(rules, seed);
        List<String> warnings = planner.feasibilityWarnings(students, halls);
        for (String warning : warnings) {
            System.out.println(warning);
        }
        try {
            planner.generate(students, halls);
        } catch (SeatingException e) {
            System.out.println("Seating failed: " + e.getMessage());
            planGenerated = false;
            return;
        }
        assignInvigilators();
        planGenerated = true;
        lastPlanner = planner;
        lastSeed = seed;
        System.out.println("Seating plan generated for " + students.size()
                + " students in " + halls.size() + " hall(s) with seed " + seed + ".");
        System.out.println("Search nodes visited: " + planner.getNodesVisited() + ".");
    }

    private void assignInvigilators() {
        if (invigilators.isEmpty()) {
            return;
        }
        for (int i = 0; i < halls.size(); i++) {
            Invigilator inv = invigilators.get(i % invigilators.size());
            halls.get(i).setInvigilator(inv);
        }
    }

    private void printChartOption() {
        if (!planGenerated) {
            System.out.println("No plan generated yet. Use option 5 first.");
            return;
        }
        printChart(halls);
    }

    private void searchSeat() {
        String rollNo = readLine("Enter roll number: ").trim();
        for (ExamHall hall : halls) {
            Seat seat = hall.findSeatByRollNo(rollNo);
            if (seat != null) {
                System.out.println("Roll number " + rollNo + " is seated in "
                        + hall.getName() + ", Row " + seat.getRow()
                        + ", Col " + seat.getCol() + ".");
                return;
            }
        }
        boolean exists = false;
        for (Student s : students) {
            if (s.getRollNo().equalsIgnoreCase(rollNo)) {
                exists = true;
                break;
            }
        }
        if (exists) {
            System.out.println("Roll number " + rollNo
                    + " exists but has no seat yet. Generate a plan first (5).");
        } else {
            System.out.println("No student with roll number " + rollNo + " found.");
        }
    }

    private void validatePlan() {
        if (!planGenerated || lastPlanner == null) {
            System.out.println("No plan generated yet. Use option 5 first.");
            return;
        }
        List<String> violations = lastPlanner.validate(halls);
        if (violations.isEmpty()) {
            System.out.println("Validation passed: 0 violations. The plan is valid.");
        } else {
            System.out.println("Validation found " + violations.size() + " violation(s):");
            for (String v : violations) {
                System.out.println(" - " + v);
            }
        }
    }

    private void saveChart() {
        if (!planGenerated) {
            System.out.println("No plan generated yet. Use option 5 first.");
            return;
        }
        String filename = readLine("File name (default seating-chart.txt): ").trim();
        if (filename.isEmpty()) {
            filename = "seating-chart.txt";
        }
        try {
            saveChartToFile(halls, filename);
            System.out.println("Seating chart saved to " + filename + ".");
        } catch (IOException e) {
            System.out.println("Could not save file: " + e.getMessage());
        }
    }

    private void showStats() {
        System.out.println();
        System.out.println("----- Stats -----");
        System.out.println("Total students: " + students.size());
        System.out.println("Total invigilators: " + invigilators.size());
        int totalSeats = 0;
        for (ExamHall hall : halls) {
            totalSeats += hall.getTotalSeats();
        }
        System.out.println("Total halls: " + halls.size() + " (" + totalSeats + " seats)");
        System.out.println("Students per subject:");
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Student s : students) {
            String code = s.getSubject().getCode();
            counts.put(code, counts.getOrDefault(code, 0) + 1);
        }
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            System.out.println("  " + entry.getKey() + ": " + entry.getValue());
        }
        System.out.println("Occupancy per hall:");
        for (ExamHall hall : halls) {
            System.out.println("  " + hall.getName() + ": "
                    + hall.getOccupiedCount() + "/" + hall.getTotalSeats() + " seats");
        }
        if (planGenerated && lastPlanner != null) {
            List<String> violations = lastPlanner.validate(halls);
            System.out.println("Violations in current plan: " + violations.size());
            System.out.println("Last seed used: " + lastSeed);
        } else {
            System.out.println("No plan generated yet.");
        }
    }

    private void loadDemoData() {
        students.clear();
        invigilators.clear();
        halls.clear();
        students.addAll(createDemoStudents());
        halls.add(createDemoHall());
        invigilators.addAll(createDemoInvigilators());
        planGenerated = false;
        lastPlanner = null;
        System.out.println("Demo data loaded: 20 students (9 OOP, 5 DSA, 6 MTH), "
                + "1 hall (Hall A, 4 rows x 5 cols), 2 invigilators.");
        System.out.println("Use option 5 to generate the seating plan.");
    }
}
