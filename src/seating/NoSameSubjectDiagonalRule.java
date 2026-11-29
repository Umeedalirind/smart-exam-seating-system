package seating;

/** No two students of the same subject sit next to each other (8 directions, diagonals included). */
public class NoSameSubjectDiagonalRule implements SeatingRule {

    private static final int[][] DIRECTIONS = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1},
        {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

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
                    && neighbour.getOccupant().getSubject().equals(student.getSubject())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public String getDescription() {
        return "No two students of the same subject sit next to each other, diagonals included (8 directions).";
    }
}
