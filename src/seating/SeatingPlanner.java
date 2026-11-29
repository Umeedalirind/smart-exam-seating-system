package seating;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Generates seating plans.
 *
 * Algorithm: greedy placement with real backtracking (depth-first search).
 * Seats are filled row by row, hall 1 first, then hall 2, and so on.
 * At each seat the planner tries students from the largest remaining
 * subject group first, and only students that satisfy every active
 * rule at that seat. If no student fits a seat, the planner backtracks
 * and changes earlier seats. If the search is exhausted, the plan is
 * impossible and a SeatingImpossibleException is thrown.
 *
 * Students are shuffled inside each subject group with a seed, so the
 * same seed always gives the same plan and a different seed gives a
 * different plan.
 */
public class SeatingPlanner {

    /** Safety limit so an impossible instance can never hang the search. */
    private static final long MAX_NODES = 500000L;

    private final List<SeatingRule> rules;
    private final Random random;
    private long nodesVisited;

    public SeatingPlanner(List<SeatingRule> rules, long seed) {
        if (rules == null || rules.isEmpty()) {
            throw new IllegalArgumentException("At least one seating rule is required.");
        }
        this.rules = new ArrayList<>(rules);
        this.random = new Random(seed);
        this.nodesVisited = 0;
    }

    public List<SeatingRule> getRules() {
        return Collections.unmodifiableList(rules);
    }

    public long getNodesVisited() {
        return nodesVisited;
    }

    public boolean usesDiagonalRule() {
        for (SeatingRule rule : rules) {
            if (rule instanceof NoSameSubjectDiagonalRule) {
                return true;
            }
        }
        return false;
    }

    public boolean usesDepartmentRule() {
        for (SeatingRule rule : rules) {
            if (rule instanceof NoSameDepartmentRule) {
                return true;
            }
        }
        return false;
    }

    /**
     * Maximum students of one subject that can ever be seated apart in
     * this hall. 4-direction: a chessboard colouring gives ceil(seats / 2).
     * 8-direction: kings on a board give ceil(rows / 2) * ceil(cols / 2).
     */
    public int maxSameSubjectPerHall(ExamHall hall) {
        if (usesDiagonalRule()) {
            int rows = (hall.getRows() + 1) / 2;
            int cols = (hall.getCols() + 1) / 2;
            return rows * cols;
        }
        return (hall.getTotalSeats() + 1) / 2;
    }

    /** Counts students per subject code, in first-seen order. */
    public Map<String, Integer> countBySubject(List<Student> students) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Student s : students) {
            String code = s.getSubject().getCode();
            counts.put(code, counts.getOrDefault(code, 0) + 1);
        }
        return counts;
    }

    /**
     * Feasibility pre-check, run BEFORE placing anyone. Returns warning
     * messages (empty list when everything fits). A warning means one
     * subject has more students than can ever be seated apart under the
     * active rules in these halls. The plan is still attempted after a
     * warning, and it fails with SeatingImpossibleException if no valid
     * arrangement exists.
     */
    public List<String> feasibilityWarnings(List<Student> students, List<ExamHall> halls) {
        List<String> warnings = new ArrayList<>();
        Map<String, Integer> counts = countBySubject(students);
        int totalMax = 0;
        for (ExamHall hall : halls) {
            totalMax += maxSameSubjectPerHall(hall);
        }
        String mode = usesDiagonalRule() ? "8-direction" : "4-direction";
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > totalMax) {
                warnings.add("WARNING: " + entry.getValue() + " students take subject "
                        + entry.getKey() + ", but at most " + totalMax
                        + " of them can ever be seated apart under " + mode
                        + " rules in these halls. The plan will be attempted, "
                        + "but it may be impossible.");
            }
        }
        return warnings;
    }

    /**
     * Generates a plan for all students across all halls. Hall 1 is
     * filled first, then hall 2, and so on, so overflow students flow
     * into the next hall automatically.
     */
    public void generate(List<Student> students, List<ExamHall> halls)
            throws SeatingException {
        if (students == null || students.isEmpty()) {
            throw new SeatingException("No students to seat.");
        }
        if (halls == null || halls.isEmpty()) {
            throw new SeatingException("No exam halls available.");
        }
        int totalSeats = 0;
        for (ExamHall hall : halls) {
            totalSeats += hall.getTotalSeats();
        }
        if (students.size() > totalSeats) {
            throw new HallCapacityException("Not enough seats: " + students.size()
                    + " students but only " + totalSeats + " seats across "
                    + halls.size() + " hall(s). Add another hall or remove students.");
        }

        // Group by subject and shuffle inside each group with the seed.
        Map<String, List<Student>> groups = new LinkedHashMap<>();
        for (Student s : students) {
            groups.computeIfAbsent(s.getSubject().getCode(), k -> new ArrayList<>()).add(s);
        }
        for (List<Student> group : groups.values()) {
            Collections.shuffle(group, random);
        }
        List<Student> remaining = new ArrayList<>();
        for (List<Student> group : groups.values()) {
            remaining.addAll(group);
        }

        // All seats in order: hall 1 row-major, then hall 2, and so on.
        List<SeatSlot> slots = new ArrayList<>();
        for (ExamHall hall : halls) {
            for (int r = 1; r <= hall.getRows(); r++) {
                for (int c = 1; c <= hall.getCols(); c++) {
                    slots.add(new SeatSlot(hall, hall.getSeat(r, c)));
                }
            }
        }

        nodesVisited = 0;
        boolean solved = placeNext(slots, 0, remaining);
        if (!solved) {
            throw new SeatingImpossibleException("No valid seating arrangement exists "
                    + "for " + students.size() + " students under the active rules ("
                    + describeRules() + "). Try fewer students of the largest subject, "
                    + "more halls, or a lower strictness level.");
        }
    }

    private String describeRules() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rules.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(rules.get(i).getDescription());
        }
        return sb.toString();
    }

    /** Depth-first search with backtracking over the seat list. */
    private boolean placeNext(List<SeatSlot> slots, int index, List<Student> remaining) {
        if (remaining.isEmpty()) {
            return true;
        }
        if (index >= slots.size()) {
            return false;
        }
        nodesVisited++;
        if (nodesVisited > MAX_NODES) {
            return false;
        }
        SeatSlot slot = slots.get(index);
        for (Student candidate : orderedCandidates(remaining)) {
            if (canPlace(slot, candidate)) {
                int pos = remaining.indexOf(candidate);
                remaining.remove(pos);
                slot.seat.assign(candidate);
                if (placeNext(slots, index + 1, remaining)) {
                    return true;
                }
                slot.seat.clear();
                remaining.add(pos, candidate);
            }
        }
        return false;
    }

    /** Candidates ordered largest remaining subject group first. */
    private List<Student> orderedCandidates(List<Student> remaining) {
        Map<String, List<Student>> groups = new LinkedHashMap<>();
        for (Student s : remaining) {
            groups.computeIfAbsent(s.getSubject().getCode(), k -> new ArrayList<>()).add(s);
        }
        List<List<Student>> ordered = new ArrayList<>(groups.values());
        ordered.sort((a, b) -> Integer.compare(b.size(), a.size()));
        List<Student> result = new ArrayList<>();
        for (List<Student> group : ordered) {
            result.addAll(group);
        }
        return result;
    }

    private boolean canPlace(SeatSlot slot, Student candidate) {
        for (SeatingRule rule : rules) {
            if (!rule.isValid(slot.seat, candidate, slot.hall)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Validates a finished plan: re-checks every occupied seat against
     * every active rule and returns one message per violation.
     * An empty list means the plan is valid (0 violations).
     */
    public List<String> validate(List<ExamHall> halls) {
        List<String> violations = new ArrayList<>();
        boolean subjectRule = false;
        boolean diagonalRule = false;
        boolean departmentRule = false;
        for (SeatingRule rule : rules) {
            if (rule instanceof NoSameSubjectDiagonalRule) {
                diagonalRule = true;
                subjectRule = true;
            } else if (rule instanceof NoSameSubjectRule) {
                subjectRule = true;
            } else if (rule instanceof NoSameDepartmentRule) {
                departmentRule = true;
            }
        }
        for (ExamHall hall : halls) {
            for (int r = 1; r <= hall.getRows(); r++) {
                for (int c = 1; c <= hall.getCols(); c++) {
                    Seat seat = hall.getSeat(r, c);
                    if (!seat.isOccupied()) {
                        continue;
                    }
                    checkPair(hall, seat, r, c + 1, subjectRule, diagonalRule,
                            departmentRule, violations);
                    checkPair(hall, seat, r + 1, c, subjectRule, diagonalRule,
                            departmentRule, violations);
                    if (diagonalRule) {
                        checkPair(hall, seat, r + 1, c + 1, subjectRule, diagonalRule,
                                departmentRule, violations);
                        checkPair(hall, seat, r + 1, c - 1, subjectRule, diagonalRule,
                                departmentRule, violations);
                    }
                }
            }
        }
        return violations;
    }

    private void checkPair(ExamHall hall, Seat seat, int r2, int c2,
            boolean subjectRule, boolean diagonalRule, boolean departmentRule,
            List<String> violations) {
        if (r2 < 1 || r2 > hall.getRows() || c2 < 1 || c2 > hall.getCols()) {
            return;
        }
        Seat other = hall.getSeat(r2, c2);
        if (!other.isOccupied()) {
            return;
        }
        Student a = seat.getOccupant();
        Student b = other.getOccupant();
        String where = hall.getName() + ": Row " + seat.getRow() + " Col " + seat.getCol()
                + " (" + a.getRollNo() + ") next to Row " + r2 + " Col " + c2
                + " (" + b.getRollNo() + ")";
        if (subjectRule && a.getSubject().equals(b.getSubject())) {
            violations.add(where + " share subject " + a.getSubject().getCode());
        }
        boolean isDiagonal = (r2 != seat.getRow() && c2 != seat.getCol());
        if (departmentRule && !isDiagonal
                && a.getDepartment().equalsIgnoreCase(b.getDepartment())) {
            violations.add(where + " share department " + a.getDepartment());
        }
    }

    /** One seat together with the hall it belongs to. */
    private static class SeatSlot {
        final ExamHall hall;
        final Seat seat;

        SeatSlot(ExamHall hall, Seat seat) {
            this.hall = hall;
            this.seat = seat;
        }
    }
}
