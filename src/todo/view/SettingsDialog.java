package todo.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

import todo.model.Priority;
import todo.model.Settings;

/** Settings view: default priority, delete confirmation, text size. */
public class SettingsDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private static final String[] SIZE_NAMES = {"Small", "Medium", "Large"};
    private static final int[] SIZES = {12, 14, 18};

    private final Settings settings;
    private boolean saved;

    private final JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
    private final JComboBox<String> sizeBox = new JComboBox<>(SIZE_NAMES);
    private final JCheckBox confirmBox = new JCheckBox("Ask before deleting a task");

    public SettingsDialog(Frame owner, Settings settings) {
        super(owner, "Settings", true);
        this.settings = settings;

        priorityBox.setSelectedItem(settings.getDefaultPriority());
        confirmBox.setSelected(settings.isConfirmDelete());
        for (int i = 0; i < SIZES.length; i++) {
            if (SIZES[i] == settings.getFontSize()) sizeBox.setSelectedIndex(i);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(14, 14, 6, 14));
        addRow(form, 0, "Default priority for new tasks", 'D', priorityBox);
        addRow(form, 1, "Text size in task list", 'x', sizeBox);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(6, 4, 4, 4);
        form.add(confirmBox, c);

        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");
        save.addActionListener(e -> {
            settings.setDefaultPriority((Priority) priorityBox.getSelectedItem());
            settings.setConfirmDelete(confirmBox.isSelected());
            settings.setFontSize(SIZES[sizeBox.getSelectedIndex()]);
            saved = true;
            dispose();
        });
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
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
    }

    public boolean wasSaved() {
        return saved;
    }

    public Settings getSettings() {
        return settings;
    }

    private void addRow(JPanel p, int row, String text, char mnemonic, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 4, 4, 12);
        c.anchor = GridBagConstraints.WEST;
        JLabel l = new JLabel(text);
        l.setDisplayedMnemonic(mnemonic);
        l.setLabelFor(field);
        c.gridx = 0;
        p.add(l, c);
        c.gridx = 1;
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        p.add(field, c);
    }
}
