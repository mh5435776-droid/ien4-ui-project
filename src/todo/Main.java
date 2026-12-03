package todo;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import todo.controller.TaskController;
import todo.model.Priority;
import todo.model.Settings;
import todo.model.Task;
import todo.model.TaskStore;
import todo.view.MainFrame;

/** Application entry point. Data is stored in the "data" folder next to where the app is started. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // fall back to the default look and feel
            }
            Path dir = Paths.get("data");
            Settings settings = new Settings(dir.resolve("settings.properties"));
            TaskStore store = new TaskStore(dir.resolve("tasks.csv"));
            boolean firstRun = !store.fileExists();
            try {
                settings.load();
                store.load();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "Saved data could not be read, starting empty:\n" + e.getMessage(),
                        "Load problem", JOptionPane.WARNING_MESSAGE);
            }
            TaskController controller = new TaskController(store, settings);
            if (firstRun) {
                addSamples(controller);
            }
            new MainFrame(controller).setVisible(true);
        });
    }

    private static void addSamples(TaskController c) {
        LocalDate today = LocalDate.now();
        try {
            c.add(new Task("Finish UI assignment", "Requirements, wireframes, app, usability test",
                    today.plusDays(1), Priority.HIGH, "School", false));
            c.add(new Task("Buy groceries", "Milk, eggs, bread", today.plusDays(3),
                    Priority.MEDIUM, "Personal", false));
            c.add(new Task("Email study group", "", null, Priority.LOW, "School", true));
        } catch (IOException ignored) {
            // samples are optional
        }
    }
}
