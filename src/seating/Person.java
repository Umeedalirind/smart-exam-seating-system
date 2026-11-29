package seating;

/**
 * Abstract base class for people in the exam system.
 * Demonstrates abstraction: common state and behaviour for
 * every person, with role-specific details left to subclasses.
 */
public abstract class Person {
    private String name;

    public Person(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name must not be empty.");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name must not be empty.");
        }
        this.name = name.trim();
    }

    /** Returns the role of this person, for example "Student". */
    public abstract String getRole();
}
