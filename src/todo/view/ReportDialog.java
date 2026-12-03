package todo.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.KeyStroke;

import todo.controller.TaskController;

/** Report view: summary statistics about all tasks. */
public class ReportDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    public ReportDialog(Frame owner, TaskController controller) {
        super(owner, "Task Report", true);
        TaskController.Stats s = controller.stats();

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(s.percentDone());
        bar.setStringPainted(true);
        bar.setString(s.percentDone() + "% completed");
        bar.getAccessibleContext().setAccessibleName("Completion progress");

        JPanel grid = new JPanel(new GridLayout(0, 2, 12, 6));
        row(grid, "Total tasks", s.total);
        row(grid, "Completed", s.completed);
        row(grid, "Active", s.active);
        row(grid, "Overdue", s.overdue);
        row(grid, "Due today", s.dueToday);
        row(grid, "Active - High priority", s.high);
        row(grid, "Active - Medium priority", s.medium);
        row(grid, "Active - Low priority", s.low);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        center.add(bar, BorderLayout.NORTH);
        center.add(grid, BorderLayout.CENTER);

        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(close);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(close);

        setLayout(new BorderLayout());
        add(center, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
    }

    private static void row(JPanel grid, String label, int value) {
        grid.add(new JLabel(label));
        JLabel v = new JLabel(String.valueOf(value));
        v.setFont(v.getFont().deriveFont(java.awt.Font.BOLD));
        grid.add(v);
    }
}
