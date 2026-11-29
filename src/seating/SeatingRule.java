package seating;

/**
 * A seating rule decides whether a student may sit on a given seat.
 * The planner calls the same isValid() method for every rule
 * (polymorphism). Adding a new rule never changes the planner.
 */
public interface SeatingRule {
    boolean isValid(Seat seat, Student student, ExamHall hall);

    String getDescription();
}
