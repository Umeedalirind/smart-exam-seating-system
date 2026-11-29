package seating;

/** A student who takes exams. Inherits name handling from Person. */
public class Student extends Person {
    private final String rollNo;
    private final Subject subject;
    private final String department;

    public Student(String rollNo, String name, Subject subject, String department) {
        super(name);
        if (rollNo == null || rollNo.trim().isEmpty()) {
            throw new IllegalArgumentException("Roll number must not be empty.");
        }
        if (subject == null) {
            throw new IllegalArgumentException("Subject must not be null.");
        }
        this.rollNo = rollNo.trim();
        this.subject = subject;
        this.department = (department == null || department.trim().isEmpty())
                ? "General" : department.trim();
    }

    public String getRollNo() {
        return rollNo;
    }

    public Subject getSubject() {
        return subject;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public String toString() {
        return rollNo + " (" + getName() + ", " + subject.getCode() + ", " + department + ")";
    }
}
