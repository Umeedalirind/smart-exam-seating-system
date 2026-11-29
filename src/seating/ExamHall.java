package seating;

/** One exam hall: a 2D grid of seats plus an assigned invigilator. */
public class ExamHall {
    private final String name;
    private final int rows;
    private final int cols;
    private final Seat[][] grid;
    private Invigilator invigilator;

    public ExamHall(String name, int rows, int cols) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Hall name must not be empty.");
        }
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Rows and columns must be positive.");
        }
        this.name = name.trim();
        this.rows = rows;
        this.cols = cols;
        this.grid = new Seat[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = new Seat(r + 1, c + 1);
            }
        }
    }

    public String getName() {
        return name;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getTotalSeats() {
        return rows * cols;
    }

    /** Rows and columns are 1-based for the user. */
    public Seat getSeat(int row, int col) {
        if (row < 1 || row > rows || col < 1 || col > cols) {
            throw new IllegalArgumentException(
                    "Seat Row " + row + ", Col " + col + " is out of range.");
        }
        return grid[row - 1][col - 1];
    }

    public Seat[][] getGrid() {
        return grid;
    }

    public int getOccupiedCount() {
        int count = 0;
        for (Seat[] row : grid) {
            for (Seat seat : row) {
                if (seat.isOccupied()) {
                    count++;
                }
            }
        }
        return count;
    }

    public Invigilator getInvigilator() {
        return invigilator;
    }

    public void setInvigilator(Invigilator invigilator) {
        this.invigilator = invigilator;
        if (invigilator != null) {
            invigilator.assignHall(this);
        }
    }

    /** Finds the seat of a student by roll number, or null if not seated here. */
    public Seat findSeatByRollNo(String rollNo) {
        for (Seat[] row : grid) {
            for (Seat seat : row) {
                if (seat.isOccupied()
                        && seat.getOccupant().getRollNo().equalsIgnoreCase(rollNo)) {
                    return seat;
                }
            }
        }
        return null;
    }
}
