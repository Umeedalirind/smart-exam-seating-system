package seating;

/** Thrown when the total seats across all halls are fewer than the students. */
public class HallCapacityException extends SeatingException {
    public HallCapacityException(String message) {
        super(message);
    }
}
