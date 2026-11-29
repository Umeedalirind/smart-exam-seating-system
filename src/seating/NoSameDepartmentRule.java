package seating;

/** No two students of the same department sit next to each other (4 directions). */
public class NoSameDepartmentRule implements SeatingRule {

    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    @Override
    public boolean isValid(Seat seat, Student student, ExamHall hall) {
        for (int[] d : DIRECTIONS) {
            int r = seat.getRow() + d[0];
            int c = seat.getCol() + d[1];
            if (r < 1 || r > hall.getRows() || c < 1 || c > hall.getCols()) {
                continue;
            }
            Seat neighbour = hall.getSeat(r, c);
            if (neighbour.isOccupied()
                    && neighbour.getOccupant().getDepartment()
                            .equalsIgnoreCase(student.getDepartment())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getDescription() {
        return "No two students of the same department sit next to each other (up, down, left, right).";
    }
}
