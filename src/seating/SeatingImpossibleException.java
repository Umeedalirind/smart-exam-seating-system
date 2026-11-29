package seating;

/** Thrown when no valid seating arrangement exists under the active rules. */
public class SeatingImpossibleException extends SeatingException {
    public SeatingImpossibleException(String message) {
        super(message);
    }
}
