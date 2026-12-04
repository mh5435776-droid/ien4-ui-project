package todo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import todo.controller.TaskController;
import todo.model.Priority;
import todo.model.Task;

/** Modal form for adding or editing a task. Validation errors appear next to each field. */
public class TaskDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private static final String[] CATEGORIES = {"General", "School", "Work", "Personal", "Shopping"};

    private final TaskController controller;
    private final Task original; // null when adding
    private Task result;

    private final JTextField titleField = new JTextField(28);
    private final JTextArea descArea = new JTextArea(4, 28);
    private final JTextField dueField = new JTextField(10);
    private final JRadioButton highRb = new JRadioButton("High");
    private final JRadioButton mediumRb = new JRadioButton("Medium");
    private final JRadioButton lowRb = new JRadioButton("Low");
    private final JComboBox<String> categoryBox = new JComboBox<>(CATEGORIES);
    private final JCheckBox doneBox = new JCheckBox("Mark as completed");
    private final JPanel duePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JLabel titleErr = errorLabel();
    private final JLabel descErr = errorLabel();
    private final JLabel dueErr = errorLabel();

    public TaskDialog(Frame owner, TaskController controller, Task original) {
        super(owner, original == null ? "Add Task" : "Edit Task", true);
        this.controller = controller;
        this.original = original;
        buildUi();
        fillFields();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
    }

    /** Returns the new/edited task, or null if the user cancelled. */
    public Task getResult() {
        return result;
    }

    private static JLabel errorLabel() {
        JLabel l = new JLabel(" ");
        l.setForeground(new Color(0xB0, 0x00, 0x20));
        l.setPreferredSize(new Dimension(300, 20)); // reserve space so the layout does not jump
        return l;
    }

    private void buildUi() {
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        categoryBox.setEditable(true);
        ButtonGroup group = new ButtonGroup();
        group.add(highRb);
        group.add(mediumRb);
        group.add(lowRb);
        JPanel prioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        prioPanel.add(highRb);
        prioPanel.add(mediumRb);
        prioPanel.add(lowRb);

        titleField.getAccessibleContext().setAccessibleName("Title");
        descArea.getAccessibleContext().setAccessibleName("Description");
        dueField.getAccessibleContext().setAccessibleName("Due date");
        dueField.setToolTipText("Optional. Format: yyyy-MM-dd");

        clearErrorOnEdit(titleField.getDocument(), titleErr);
        clearErrorOnEdit(descArea.getDocument(), descErr);
        clearErrorOnEdit(dueField.getDocument(), dueErr);

        JButton todayBtn = new JButton("Today");
        todayBtn.setToolTipText("Set the due date to today");
        todayBtn.addActionListener(e -> dueField.setText(LocalDate.now().toString()));
        JButton weekBtn = new JButton("+7 days");
        weekBtn.setToolTipText("Set the due date to one week from today");
        weekBtn.addActionListener(e -> dueField.setText(LocalDate.now().plusDays(7).toString()));
        duePanel.add(dueField);
        duePanel.add(todayBtn);
        duePanel.add(weekBtn);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        int row = 0;
        addRow(form, row++, "Title *", 'T', titleField, titleErr, false);
        addRow(form, row++, "Description", 'D', new JScrollPane(descArea), descErr, true);
        addRow(form, row++, "Due date (yyyy-MM-dd)", 'u', duePanel, dueErr, false);
        addRow(form, row++, "Priority", 'P', prioPanel, null, false);
        addRow(form, row++, "Category", 'C', categoryBox, null, false);
        addRow(form, row++, "", ' ', doneBox, null, false);

        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(save);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(save);
        buttons.add(cancel);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void addRow(JPanel p, int row, String label, char mnemonic, JComponent field,
                        JLabel err, boolean grow) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.NORTHWEST;

        JLabel l = new JLabel(label);
        if (mnemonic != ' ') {
            l.setDisplayedMnemonic(mnemonic);
            l.setLabelFor(field == duePanel ? dueField : (field instanceof JScrollPane ? descArea : field));
        }
        c.gridx = 0;
        c.weightx = 0;
        p.add(l, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = (field instanceof JTextField && field == dueField) ? GridBagConstraints.NONE
                : GridBagConstraints.HORIZONTAL;
        c.weighty = grow ? 1 : 0;
        if (grow) {
            c.fill = GridBagConstraints.BOTH;
        }
        p.add(field, c);

        c.gridx = 2;
        c.weightx = 0;
        c.weighty = 0;
        c.fill = GridBagConstraints.NONE;
        if (err != null) {
            p.add(err, c);
        }
    }

    private void clearErrorOnEdit(javax.swing.text.Document doc, JLabel err) {
        doc.addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { err.setText(" "); }
            @Override public void removeUpdate(DocumentEvent e) { err.setText(" "); }
            @Override public void changedUpdate(DocumentEvent e) { err.setText(" "); }
        });
    }

    private void fillFields() {
        Priority p = controller.getSettings().getDefaultPriority();
        if (original != null) {
            titleField.setText(original.getTitle());
            descArea.setText(original.getDescription());
            dueField.setText(original.getDueDate() == null ? "" : original.getDueDate().toString());
            p = original.getPriority();
            categoryBox.setSelectedItem(original.getCategory());
            doneBox.setSelected(original.isDone());
        }
        highRb.setSelected(p == Priority.HIGH);
        mediumRb.setSelected(p == Priority.MEDIUM);
        lowRb.setSelected(p == Priority.LOW);
        // clear any errors triggered by setText above
        titleErr.setText(" ");
        descErr.setText(" ");
        dueErr.setText(" ");
    }

    private void onSave() {
        Map<String, String> errors = controller.validate(
                titleField.getText(), descArea.getText(), dueField.getText());
        titleErr.setText(errors.getOrDefault("title", " "));
        descErr.setText(errors.getOrDefault("description", " "));
        dueErr.setText(errors.getOrDefault("due", " "));
        if (!errors.isEmpty()) {
            if (errors.containsKey("title")) titleField.requestFocusInWindow();
            else if (errors.containsKey("description")) descArea.requestFocusInWindow();
            else dueField.requestFocusInWindow();
            return;
        }
        Priority prio = highRb.isSelected() ? Priority.HIGH : lowRb.isSelected() ? Priority.LOW : Priority.MEDIUM;
        String category = String.valueOf(categoryBox.getSelectedItem()).trim();
        if (category.isEmpty()) {
            category = "General";
        }
        Task t = original == null
                ? new Task("", "", null, prio, category, false)
                : new Task(original);
        t.setTitle(titleField.getText().trim());
        t.setDescription(descArea.getText().trim());
        t.setDueDate(controller.parseDue(dueField.getText()));
        t.setPriority(prio);
        t.setCategory(category);
        t.setDone(doneBox.isSelected());
        result = t;
        dispose();
    }
}
