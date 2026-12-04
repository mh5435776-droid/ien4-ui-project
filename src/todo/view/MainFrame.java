package todo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.Comparator;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

import todo.controller.StatusFilter;
import todo.controller.TaskController;
import todo.model.Priority;
import todo.model.Task;

/** Main window: task table, search/filter bar, menu bar, toolbar and status bar. */
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final String ALL_PRIORITIES = "All priorities";

    private final TaskController controller;
    private final TaskTableModel tableModel = new TaskTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<StatusFilter> statusBox = new JComboBox<>(StatusFilter.values());
    private final JComboBox<Object> priorityBox = new JComboBox<>();
    private final JLabel statusBar = new JLabel(" ");
    private String baseStatus = " ";

    private Action addAction, editAction, deleteAction, toggleAction, reportAction,
            settingsAction, exportAction, exitAction, findAction, aboutAction;

    public MainFrame(TaskController controller) {
        super("To-Do List");
        this.controller = controller;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        createActions();
        setJMenuBar(createMenuBar());
        buildLayout();
        configureTable();
        applySettings();
        refresh();

        setSize(900, 560);
        setMinimumSize(new Dimension(640, 360));
        setLocationRelativeTo(null);
    }

    // ---------------------------------------------------------------- actions

    @SuppressWarnings("deprecation") // works on every Java version (Ctrl on Windows/Linux, Cmd on Mac)
    private static KeyStroke ctrl(int key) {
        return KeyStroke.getKeyStroke(key, Toolkit.getDefaultToolkit().getMenuShortcutKeyMask());
    }

    private Action action(String name, int mnemonic, KeyStroke accel, String tip, Runnable r) {
        AbstractAction a = new AbstractAction(name) {
            private static final long serialVersionUID = 1L;
            @Override public void actionPerformed(ActionEvent e) { r.run(); }
        };
        if (mnemonic != 0) a.putValue(Action.MNEMONIC_KEY, mnemonic);
        if (accel != null) a.putValue(Action.ACCELERATOR_KEY, accel);
        a.putValue(Action.SHORT_DESCRIPTION, tip);
        return a;
    }

    private void createActions() {
        addAction = action("Add Task", KeyEvent.VK_A, ctrl(KeyEvent.VK_N), "Add a new task (Ctrl+N)", this::addTask);
        editAction = action("Edit Task", KeyEvent.VK_E, ctrl(KeyEvent.VK_E), "Edit the selected task (Ctrl+E)", this::editTask);
        deleteAction = action("Delete Task", KeyEvent.VK_D, KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0),
                "Delete the selected task (Del)", this::deleteTask);
        toggleAction = action("Done / Undone", KeyEvent.VK_M, ctrl(KeyEvent.VK_D),
                "Mark the selected task as done or not done (Ctrl+D)", this::toggleDone);
        reportAction = action("Report", KeyEvent.VK_R, ctrl(KeyEvent.VK_R), "Show task statistics (Ctrl+R)",
                () -> new ReportDialog(this, controller).setVisible(true));
        settingsAction = action("Settings", KeyEvent.VK_S, ctrl(KeyEvent.VK_COMMA), "Open settings (Ctrl+,)", this::openSettings);
        exportAction = action("Export to CSV...", KeyEvent.VK_X, ctrl(KeyEvent.VK_S),
                "Export the visible tasks to a CSV file (Ctrl+S)", this::exportCsv);
        exitAction = action("Exit", KeyEvent.VK_Q, ctrl(KeyEvent.VK_Q), "Close the application (Ctrl+Q)", this::dispose);
        findAction = action("Find", KeyEvent.VK_F, ctrl(KeyEvent.VK_F), "Jump to the search box (Ctrl+F)",
                () -> { searchField.requestFocusInWindow(); searchField.selectAll(); });
        aboutAction = action("About", KeyEvent.VK_A, null, "About this application", () ->
                JOptionPane.showMessageDialog(this,
                        "To-Do List\nJava Swing desktop application (IEN4 UI project)\n\n"
                                + "Shortcuts: Ctrl+N add, Ctrl+E edit, Del delete, Ctrl+D done,\n"
                                + "Ctrl+F search, Ctrl+R report, Ctrl+S export, Ctrl+, settings.",
                        "About", JOptionPane.INFORMATION_MESSAGE));
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        file.setMnemonic(KeyEvent.VK_F);
        file.add(new JMenuItem(addAction));
        file.add(new JMenuItem(exportAction));
        file.addSeparator();
        file.add(new JMenuItem(exitAction));

        JMenu edit = new JMenu("Edit");
        edit.setMnemonic(KeyEvent.VK_E);
        edit.add(new JMenuItem(editAction));
        edit.add(new JMenuItem(deleteAction));
        edit.add(new JMenuItem(toggleAction));
        edit.addSeparator();
        edit.add(new JMenuItem(findAction));

        JMenu view = new JMenu("View");
        view.setMnemonic(KeyEvent.VK_V);
        view.add(new JMenuItem(reportAction));
        view.add(new JMenuItem(settingsAction));

        JMenu help = new JMenu("Help");
        help.setMnemonic(KeyEvent.VK_H);
        help.add(new JMenuItem(aboutAction));

        bar.add(file);
        bar.add(edit);
        bar.add(view);
        bar.add(help);
        return bar;
    }

    // ----------------------------------------------------------------- layout

    private void buildLayout() {
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        for (Action a : new Action[] {addAction, editAction, deleteAction, toggleAction}) {
            toolbar.add(new JButton(a));
        }
        toolbar.addSeparator();
        toolbar.add(new JButton(reportAction));
        toolbar.add(new JButton(settingsAction));

        priorityBox.addItem(ALL_PRIORITIES);
        for (Priority p : Priority.values()) priorityBox.addItem(p);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setDisplayedMnemonic('S');
        searchLabel.setLabelFor(searchField);
        searchField.setToolTipText("Search in title, description and category (Ctrl+F)");
        searchField.getAccessibleContext().setAccessibleName("Search");
        statusBox.getAccessibleContext().setAccessibleName("Filter by status");
        priorityBox.getAccessibleContext().setAccessibleName("Filter by priority");

        JButton clear = new JButton("Clear filters");
        clear.addActionListener(e -> {
            searchField.setText("");
            statusBox.setSelectedItem(StatusFilter.ALL);
            priorityBox.setSelectedIndex(0);
        });

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filters.add(searchLabel);
        filters.add(searchField);
        filters.add(statusBox);
        filters.add(priorityBox);
        filters.add(clear);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        statusBox.addActionListener(e -> refresh());
        priorityBox.addActionListener(e -> refresh());

        JPanel north = new JPanel(new BorderLayout());
        north.add(toolbar, BorderLayout.NORTH);
        north.add(filters, BorderLayout.SOUTH);

        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        setLayout(new BorderLayout());
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
    }

    private void configureTable() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        @SuppressWarnings("unchecked")
        TableRowSorter<TaskTableModel> sorter = (TableRowSorter<TaskTableModel>) table.getRowSorter();
        sorter.setComparator(3, Comparator.comparingInt(o -> ((Priority) o).ordinal()));

        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(340);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                Task task = tableModel.getTask(t.convertRowIndexToModel(row));
                c.setFont(t.getFont());
                if (!sel) {
                    if (task.isDone()) c.setForeground(Color.GRAY);
                    else if (col == 3) {
                        c.setForeground(priorityColor(task.getPriority()));
                        if (task.getPriority() == Priority.HIGH) c.setFont(t.getFont().deriveFont(Font.BOLD));
                    }
                    else if (task.isOverdue() && col == 2) c.setForeground(new Color(0xB0, 0x00, 0x20));
                    else c.setForeground(t.getForeground());
                }
                return c;
            }
        };
        table.setDefaultRenderer(String.class, renderer);
        table.setDefaultRenderer(Priority.class, renderer);

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.columnAtPoint(e.getPoint()) != 0
                        && table.rowAtPoint(e.getPoint()) >= 0) {
                    editTask();
                }
            }
        });
        table.getSelectionModel().addListSelectionListener(e -> updateActions());
        table.getAccessibleContext().setAccessibleName("Task list");

        tableModel.setOnDoneChanged((task, done) -> {
            try {
                controller.setDone(task, done);
            } catch (IOException ex) {
                showSaveError(ex);
            }
            SwingUtilities.invokeLater(this::refresh); // let the checkbox editor finish first
        });
    }

    private static Color priorityColor(Priority p) {
        switch (p) {
            case HIGH: return new Color(0xB0, 0x00, 0x20);
            case MEDIUM: return new Color(0xA8, 0x5F, 0x00);
            default: return new Color(0x2E, 0x7D, 0x32);
        }
    }

    private void applySettings() {
        int size = controller.getSettings().getFontSize();
        Font f = table.getFont().deriveFont((float) size);
        table.setFont(f);
        table.setRowHeight(size + 12);
        table.getTableHeader().setFont(f.deriveFont(Font.BOLD));
    }

    // ---------------------------------------------------------------- refresh

    private void refresh() {
        Object p = priorityBox.getSelectedItem();
        List<Task> shown = controller.find(searchField.getText(),
                (StatusFilter) statusBox.getSelectedItem(),
                p instanceof Priority ? (Priority) p : null);
        tableModel.setTasks(shown);
        int active = controller.stats().active;
        if (controller.totalCount() == 0) {
            baseStatus = ("No tasks yet. Press Ctrl+N or click \"Add Task\" to create one.");
        } else if (shown.isEmpty()) {
            baseStatus = ("No tasks match the current search/filter.");
        } else {
            baseStatus = ("Showing " + shown.size() + " of " + controller.totalCount()
                    + " tasks  |  " + active + " active");
        }
        updateActions();
    }

    private void updateActions() {
        boolean hasSelection = table.getSelectedRow() >= 0;
        editAction.setEnabled(hasSelection);
        deleteAction.setEnabled(hasSelection);
        toggleAction.setEnabled(hasSelection);
        String hint = (!hasSelection && tableModel.getRowCount() > 0)
                ? "   |   Select a task in the list to edit, delete or mark it done." : "";
        statusBar.setText(baseStatus + hint);
    }

    private Task selectedTask() {
        int row = table.getSelectedRow();
        return row < 0 ? null : tableModel.getTask(table.convertRowIndexToModel(row));
    }

    // ------------------------------------------------------------ user actions

    private void addTask() {
        TaskDialog d = new TaskDialog(this, controller, null);
        d.setVisible(true);
        Task t = d.getResult();
        if (t != null) {
            try {
                controller.add(t);
            } catch (IOException e) {
                showSaveError(e);
            }
            refresh();
        }
    }

    private void editTask() {
        Task selected = selectedTask();
        if (selected == null) return;
        TaskDialog d = new TaskDialog(this, controller, selected);
        d.setVisible(true);
        Task edited = d.getResult();
        if (edited != null) {
            try {
                controller.update(selected, edited);
            } catch (IOException e) {
                showSaveError(e);
            }
            refresh();
        }
    }

    private void deleteTask() {
        Task selected = selectedTask();
        if (selected == null) return;
        if (controller.getSettings().isConfirmDelete()) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Delete the task \"" + selected.getTitle() + "\"?\nThis cannot be undone.",
                    "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;
        }
        try {
            controller.delete(selected);
        } catch (IOException e) {
            showSaveError(e);
        }
        refresh();
    }

    private void toggleDone() {
        Task selected = selectedTask();
        if (selected == null) return;
        try {
            controller.setDone(selected, !selected.isDone());
        } catch (IOException e) {
            showSaveError(e);
        }
        refresh();
    }

    private void openSettings() {
        SettingsDialog d = new SettingsDialog(this, controller.getSettings());
        d.setVisible(true);
        if (d.wasSaved()) {
            try {
                controller.saveSettings();
            } catch (IOException e) {
                showSaveError(e);
            }
            applySettings();
            refresh();
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export tasks to CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
        chooser.setSelectedFile(new File("tasks-export.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        if (file.exists() && JOptionPane.showConfirmDialog(this,
                file.getName() + " already exists. Overwrite it?", "Confirm overwrite",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.export(file.toPath(), controller.find(searchField.getText(),
                    (StatusFilter) statusBox.getSelectedItem(),
                    priorityBox.getSelectedItem() instanceof Priority
                            ? (Priority) priorityBox.getSelectedItem() : null));
            JOptionPane.showMessageDialog(this, "Exported to " + file.getAbsolutePath(),
                    "Export finished", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not export the file:\n" + e.getMessage(),
                    "Export failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSaveError(IOException e) {
        JOptionPane.showMessageDialog(this,
                "Your change could not be saved to disk:\n" + e.getMessage(),
                "Save failed", JOptionPane.ERROR_MESSAGE);
    }
}
