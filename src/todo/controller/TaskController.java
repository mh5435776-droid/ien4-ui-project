package todo.controller;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import todo.model.Priority;
import todo.model.Settings;
import todo.model.Task;
import todo.model.TaskStore;

/**
 * The "C" in MVC: all logic lives here (validation, search/filter, CRUD, statistics).
 * The view only calls these methods and never touches the data directly.
 */
public class TaskController {
    public static final int MAX_TITLE = 80;
    public static final int MAX_DESCRIPTION = 500;

    private final TaskStore store;
    private final Settings settings;

    public TaskController(TaskStore store, Settings settings) {
        this.store = store;
        this.settings = settings;
    }

    public Settings getSettings() {
        return settings;
    }

    public boolean hasStoredData() {
        return store.fileExists();
    }

    // ---------- CRUD ----------

    public void add(Task t) throws IOException {
        store.add(t);
        store.save();
    }

    public void update(Task original, Task edited) throws IOException {
        original.copyFrom(edited);
        store.save();
    }

    public void delete(Task t) throws IOException {
        store.remove(t);
        store.save();
    }

    public void setDone(Task t, boolean done) throws IOException {
        t.setDone(done);
        store.save();
    }

    public void saveSettings() throws IOException {
        settings.save();
    }

    public void export(Path target, List<Task> tasks) throws IOException {
        store.write(target, tasks);
    }

    // ---------- search / filter ----------

    public List<Task> find(String query, StatusFilter status, Priority priority) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Task> result = new ArrayList<>();
        for (Task t : store.all()) {
            if (status == StatusFilter.ACTIVE && t.isDone()) continue;
            if (status == StatusFilter.COMPLETED && !t.isDone()) continue;
            if (priority != null && t.getPriority() != priority) continue;
            if (!q.isEmpty()) {
                String haystack = (t.getTitle() + " " + t.getDescription() + " " + t.getCategory())
                        .toLowerCase(Locale.ROOT);
                if (!haystack.contains(q)) continue;
            }
            result.add(t);
        }
        return result;
    }

    public int totalCount() {
        return store.all().size();
    }

    // ---------- validation ----------

    /** Returns field-name -> error message. Empty map means the input is valid. */
    public Map<String, String> validate(String title, String description, String dueText) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (title == null || title.trim().isEmpty()) {
            errors.put("title", "Please enter a title.");
        } else if (title.trim().length() > MAX_TITLE) {
            errors.put("title", "Title is too long (max " + MAX_TITLE + " characters).");
        }
        if (description != null && description.length() > MAX_DESCRIPTION) {
            errors.put("description", "Description is too long (max " + MAX_DESCRIPTION + " characters).");
        }
        if (dueText != null && !dueText.trim().isEmpty()) {
            try {
                LocalDate.parse(dueText.trim());
            } catch (DateTimeParseException e) {
                errors.put("due", "Use the format yyyy-MM-dd, e.g. 2026-12-24.");
            }
        }
        return errors;
    }

    /** Call only after validate() returned no errors. */
    public LocalDate parseDue(String dueText) {
        if (dueText == null || dueText.trim().isEmpty()) {
            return null;
        }
        return LocalDate.parse(dueText.trim());
    }

    // ---------- statistics for the report view ----------

    public static class Stats {
        public int total, completed, active, overdue, dueToday, high, medium, low;

        public int percentDone() {
            return total == 0 ? 0 : Math.round(100f * completed / total);
        }
    }

    public Stats stats() {
        Stats s = new Stats();
        LocalDate today = LocalDate.now();
        for (Task t : store.all()) {
            s.total++;
            if (t.isDone()) {
                s.completed++;
                continue;
            }
            s.active++;
            if (t.isOverdue()) s.overdue++;
            if (today.equals(t.getDueDate())) s.dueToday++;
            switch (t.getPriority()) {
                case HIGH: s.high++; break;
                case MEDIUM: s.medium++; break;
                default: s.low++; break;
            }
        }
        return s;
    }
}
