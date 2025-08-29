package gui;

import models.User;
import models.Complaint;
import services.ComplaintService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class StudentDashboard extends JFrame {
    private User studentUser;
    private JTable complaintsTable;
    private DefaultTableModel tableModel;

    public StudentDashboard(User user) {
        this.studentUser = user;
        setTitle("Student Dashboard - " + user.getName());
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Complaint submission panel
        JPanel topPanel = new JPanel(new GridLayout(6, 2, 10, 5));
        JTextField titleField = new JTextField();
        String[] categories = {"Electrical", "Plumbing", "Room Maintenance", "Internet Issues", "Security"};
        JComboBox<String> categoryBox = new JComboBox<>(categories);
        String[] severityLevels = {"Low", "Medium", "High"};
        JComboBox<String> severityBox = new JComboBox<>(severityLevels);
        JTextArea descriptionArea = new JTextArea(3, 20);

        JButton submitButton = new JButton("Submit Complaint");

        topPanel.setBorder(BorderFactory.createTitledBorder("Submit New Complaint"));
        topPanel.add(new JLabel("Title:")); topPanel.add(titleField);
        topPanel.add(new JLabel("Category:")); topPanel.add(categoryBox);
        topPanel.add(new JLabel("Severity:")); topPanel.add(severityBox);
        topPanel.add(new JLabel("Description:")); topPanel.add(new JScrollPane(descriptionArea));
        topPanel.add(new JLabel("")); topPanel.add(submitButton);

        add(topPanel, BorderLayout.NORTH);

        // Complaint Table
        String[] columns = {"ID", "Title", "Category", "Severity", "Status", "Feedback", "Reopen"};
        tableModel = new DefaultTableModel(columns, 0);
        complaintsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(complaintsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Your Complaints"));
        add(scrollPane, BorderLayout.CENTER);

        // Submit complaint action
        submitButton.addActionListener(e -> {
            String title = titleField.getText().trim();
            String category = (String) categoryBox.getSelectedItem();
            String severity = (String) severityBox.getSelectedItem();
            String description = descriptionArea.getText().trim();

            if (title.isEmpty() || description.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }

            ComplaintService.submitComplaint(studentUser.getUserId(), title, category, severity, description);
            JOptionPane.showMessageDialog(this, "Complaint submitted successfully.");
            titleField.setText(""); descriptionArea.setText("");
            loadComplaints();
        });

        // Reopen or Feedback on click
        complaintsTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = complaintsTable.rowAtPoint(e.getPoint());
                int complaintId = (int) tableModel.getValueAt(row, 0);
                String status = (String) tableModel.getValueAt(row, 4);

                if (status.equals("Resolved")) {
                    String[] options = {"Reopen", "Feedback: Yes", "Feedback: No", "Cancel"};
                    int choice = JOptionPane.showOptionDialog(null, "Choose an action:",
                            "Feedback / Reopen", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                            null, options, options[3]);

                    if (choice == 0) {
                        ComplaintService.reopenComplaint(complaintId);
                        JOptionPane.showMessageDialog(null, "Complaint reopened successfully.");
                    } else if (choice == 1) {
                        ComplaintService.submitFeedback(complaintId, "Yes");
                        JOptionPane.showMessageDialog(null, "Feedback submitted: Yes.");
                    } else if (choice == 2) {
                        ComplaintService.submitFeedback(complaintId, "No");
                        JOptionPane.showMessageDialog(null, "Feedback submitted: No.");
                    }
                    loadComplaints(); // Reload complaints after any action
                }
            }
        });

        loadComplaints(); // Initial load
        setVisible(true);
    }

    private void loadComplaints() {
        tableModel.setRowCount(0); // clear previous
        List<Complaint> complaints = ComplaintService.getComplaintsByUser(studentUser.getUserId());
        for (Complaint c : complaints) {
            tableModel.addRow(new Object[]{
                    c.getComplaintId(), c.getTitle(), c.getCategory(), c.getSeverity(),
                    c.getStatus(), c.getFeedback() == null ? "N/A" : c.getFeedback(), "Click"
            });
        }
    }
}
