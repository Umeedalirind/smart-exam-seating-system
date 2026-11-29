package seating;

/** A subject (paper) that a student takes an exam in. */
public class Subject {
    private final String code;
    private final String name;

    public Subject(String code, String name) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject code must not be empty.");
        }
        this.code = code.trim().toUpperCase();
        this.name = (name == null || name.trim().isEmpty()) ? this.code : name.trim();
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Subject)) {
            return false;
        }
        return code.equals(((Subject) o).code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return code;
    }
}
