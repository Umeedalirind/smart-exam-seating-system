package seating;

/** A teacher who supervises one exam hall. Inherits name handling from Person. */
public class Invigilator extends Person {
    private ExamHall assignedHall;

    public Invigilator(String name) {
        super(name);
    }

    public ExamHall getAssignedHall() {
        return assignedHall;
    }

    public void assignHall(ExamHall hall) {
        this.assignedHall = hall;
    }

    @Override
    public String getRole() {
        return "Invigilator";
    }

    @Override
    public String toString() {
        String hall = (assignedHall == null) ? "Unassigned" : assignedHall.getName();
        return getName() + " (Invigilator, Hall: " + hall + ")";
    }
}
