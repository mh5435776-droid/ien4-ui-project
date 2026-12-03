package todo.model;

/** Priority levels for a task. */
public enum Priority {
    HIGH("High"), MEDIUM("Medium"), LOW("Low");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }

    /** Parses a stored value; falls back to MEDIUM if unknown. */
    public static Priority fromString(String s) {
        for (Priority p : values()) {
            if (p.name().equalsIgnoreCase(s) || p.label.equalsIgnoreCase(s)) {
                return p;
            }
        }
        return MEDIUM;
    }
}
