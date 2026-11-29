package seating;

/** Base class for all seating errors. */
public class SeatingException extends Exception {
    public SeatingException(String message) {
        super(message);
    }
}
