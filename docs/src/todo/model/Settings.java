package todo.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** User preferences, saved in a small .properties file. */
public class Settings {
    private final Path file;
    private Priority defaultPriority = Priority.MEDIUM;
    private boolean confirmDelete = true;
    private int fontSize = 14;

    public Settings(Path file) {
        this.file = file;
    }

    public void load() throws IOException {
        if (!Files.exists(file)) {
            return;
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            p.load(in);
        }
        defaultPriority = Priority.fromString(p.getProperty("defaultPriority", "MEDIUM"));
        confirmDelete = Boolean.parseBoolean(p.getProperty("confirmDelete", "true"));
        try {
            fontSize = Integer.parseInt(p.getProperty("fontSize", "14"));
        } catch (NumberFormatException e) {
            fontSize = 14;
        }
    }

    public void save() throws IOException {
        Properties p = new Properties();
        p.setProperty("defaultPriority", defaultPriority.name());
        p.setProperty("confirmDelete", Boolean.toString(confirmDelete));
        p.setProperty("fontSize", Integer.toString(fontSize));
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        try (OutputStream out = Files.newOutputStream(file)) {
            p.store(out, "To-Do List settings");
        }
    }

    public Priority getDefaultPriority() { return defaultPriority; }
    public void setDefaultPriority(Priority p) { this.defaultPriority = p; }
    public boolean isConfirmDelete() { return confirmDelete; }
    public void setConfirmDelete(boolean b) { this.confirmDelete = b; }
    public int getFontSize() { return fontSize; }
    public void setFontSize(int size) { this.fontSize = size; }
}
