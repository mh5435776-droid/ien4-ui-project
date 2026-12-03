package todo.view;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import javax.swing.table.AbstractTableModel;

import todo.model.Priority;
import todo.model.Task;

/** Adapts a list of tasks to a JTable. Only the "Done" column is editable. */
public class TaskTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNS = {"Done", "Title", "Due", "Priority", "Category"};

    private List<Task> tasks = new ArrayList<>();
    private BiConsumer<Task, Boolean> onDoneChanged;

    public void setOnDoneChanged(BiConsumer<Task, Boolean> callback) {
        this.onDoneChanged = callback;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = new ArrayList<>(tasks);
        fireTableDataChanged();
    }

    public Task getTask(int modelRow) {
        return tasks.get(modelRow);
    }

    @Override public int getRowCount() { return tasks.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int c) { return COLUMNS[c]; }

    @Override
    public Class<?> getColumnClass(int c) {
        if (c == 0) return Boolean.class;
        if (c == 3) return Priority.class;
        return String.class;
    }

    @Override
    public boolean isCellEditable(int row, int col) {
        return col == 0;
    }

    @Override
    public Object getValueAt(int row, int col) {
        Task t = tasks.get(row);
        switch (col) {
            case 0: return t.isDone();
            case 1: return t.getTitle();
            case 2:
                if (t.getDueDate() == null) return "";
                return t.getDueDate() + (t.isOverdue() ? "  (overdue)" : "");
            case 3: return t.getPriority();
            default: return t.getCategory();
        }
    }

    @Override
    public void setValueAt(Object value, int row, int col) {
        if (col == 0 && onDoneChanged != null) {
            onDoneChanged.accept(tasks.get(row), (Boolean) value);
        }
    }
}
