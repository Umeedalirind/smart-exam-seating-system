package seating;

/**
 * One seat in an exam hall. The occupant can only be set through
 * assign() and removed through clear(), which keeps the seat state
 * controlled from the outside (encapsulation).
 */
public class Seat {
    private final int row;
    private final int col;
    private Student occupant;

    public Seat(int row, int col) {
        this.row = row;
        this.col = col;
        this.occupant = null;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public Student getOccupant() {
        return occupant;
    }

    public boolean isOccupied() {
        return occupant != null;
    }

    /** The only way to seat a student on this seat. */
    public void assign(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Cannot assign a null student to a seat.");
        }
        if (occupant != null) {
            throw new IllegalStateException(
                    "Seat Row " + row + ", Col " + col + " is already occupied.");
        }
        this.occupant = student;
    }

    /** Removes the occupant, used when the planner backtracks. */
    public void clear() {
        this.occupant = null;
    }
}
