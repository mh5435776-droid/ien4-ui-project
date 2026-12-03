package todo.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Holds all tasks in memory and persists them to a CSV file. */
public class TaskStore {
    private static final String HEADER = "id,title,description,due,priority,category,done";

    private final Path file;
    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    public TaskStore(Path file) {
        this.file = file;
    }

    public boolean fileExists() {
        return Files.exists(file);
    }

    public List<Task> all() {
        return Collections.unmodifiableList(tasks);
    }

    public void add(Task t) {
        t.setId(nextId++);
        tasks.add(t);
    }

    public void remove(Task t) {
        tasks.remove(t);
    }

    // ---------- persistence ----------

    public void load() throws IOException {
        tasks.clear();
        nextId = 1;
        if (!Files.exists(file)) {
            return;
        }
        String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        List<List<String>> rows = parseCsv(text);
        for (int i = 1; i < rows.size(); i++) { // row 0 is the header
            List<String> r = rows.get(i);
            if (r.size() < 7) {
                continue; // skip damaged rows instead of crashing
            }
            try {
                int id = Integer.parseInt(r.get(0).trim());
                LocalDate due = r.get(3).trim().isEmpty() ? null : LocalDate.parse(r.get(3).trim());
                Task t = new Task(r.get(1), r.get(2), due, Priority.fromString(r.get(4)),
                        r.get(5), Boolean.parseBoolean(r.get(6)));
                t.setId(id);
                tasks.add(t);
                nextId = Math.max(nextId, id + 1);
            } catch (NumberFormatException | DateTimeParseException e) {
                // skip this damaged row
            }
        }
    }

    public void save() throws IOException {
        write(file, tasks);
    }

    /** Writes the given tasks to any CSV file (used for save and for export). */
    public void write(Path target, List<Task> list) throws IOException {
        StringBuilder sb = new StringBuilder(HEADER).append("\n");
        for (Task t : list) {
            sb.append(t.getId()).append(',')
              .append(quote(t.getTitle())).append(',')
              .append(quote(t.getDescription())).append(',')
              .append(t.getDueDate() == null ? "" : t.getDueDate().toString()).append(',')
              .append(t.getPriority().name()).append(',')
              .append(quote(t.getCategory())).append(',')
              .append(t.isDone()).append('\n');
        }
        if (target.getParent() != null) {
            Files.createDirectories(target.getParent());
        }
        Path tmp = target.resolveSibling(target.getFileName() + ".tmp");
        Files.write(tmp, sb.toString().getBytes(StandardCharsets.UTF_8));
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    private static String quote(String s) {
        return "\"" + (s == null ? "" : s.replace("\"", "\"\"")) + "\"";
    }

    /** Minimal CSV parser: quoted fields, escaped quotes and line breaks inside quotes. */
    static List<List<String>> parseCsv(String text) {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    field.append(c);
                }
            } else if (c == '"') {
                inQuotes = true;
            } else if (c == ',') {
                row.add(field.toString());
                field.setLength(0);
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                    i++;
                }
                row.add(field.toString());
                field.setLength(0);
                rows.add(row);
                row = new ArrayList<>();
            } else {
                field.append(c);
            }
        }
        if (field.length() > 0 || !row.isEmpty()) {
            row.add(field.toString());
            rows.add(row);
        }
        return rows;
    }
}
