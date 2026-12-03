package todo.controller;

/** Filter on the completed / active state of a task. */
public enum StatusFilter {
    ALL("All tasks"), ACTIVE("Active"), COMPLETED("Completed");

    private final String label;

    StatusFilter(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
