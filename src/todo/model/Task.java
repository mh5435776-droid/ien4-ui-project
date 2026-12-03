package todo.model;

import java.time.LocalDate;

/** A single to-do item (plain data object). */
public class Task {
    private int id;
    private String title;
    private String description;
    private LocalDate dueDate; // may be null
    private Priority priority;
    private String category;
    private boolean done;

    public Task(String title, String description, LocalDate dueDate,
                Priority priority, String category, boolean done) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.category = category;
        this.done = done;
    }

    /** Copy constructor (used so dialogs can edit a copy, not the original). */
    public Task(Task other) {
        this(other.title, other.description, other.dueDate, other.priority, other.category, other.done);
        this.id = other.id;
    }

    public boolean isOverdue() {
        return !done && dueDate != null && dueDate.isBefore(LocalDate.now());
    }

    public void copyFrom(Task o) {
        this.title = o.title;
        this.description = o.description;
        this.dueDate = o.dueDate;
        this.priority = o.priority;
        this.category = o.category;
        this.done = o.done;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public boolean isDone() { return done; }
    public void setDone(boolean done) { this.done = done; }
}
