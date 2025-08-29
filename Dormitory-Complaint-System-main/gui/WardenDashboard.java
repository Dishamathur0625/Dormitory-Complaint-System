package gui;

import models.Complaint;
import models.User;
import services.ComplaintService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class WardenDashboard extends JFrame {

    private JTable complaintsTable;
    private JButton markResolvedButton;
    private JButton markInProgressButton;
    private JButton filterButton;
    private JTextField filterCategoryField;
    private JComboBox<String> filterSeverityComboBox;
    private JLabel totalComplaintsLabel, resolvedComplaintsLabel, pendingComplaintsLabel, inProgressComplaintsLabel;

    private User loggedInUser;  // Store the logged-in user

    public WardenDashboard(User user) {
        this.loggedInUser = user;  // Store the logged-in user
        setTitle("Warden Dashboard");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Create table for complaints
        complaintsTable = new JTable();
        complaintsTable.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "Title", "Category", "Severity", "Status", "Date Created"}
        ));
        JScrollPane scrollPane = new JScrollPane(complaintsTable);
        add(scrollPane, BorderLayout.CENTER);

        // Create filter panel
        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new FlowLayout());

        filterPanel.add(new JLabel("Category:"));
        filterCategoryField = new JTextField(10);
        filterPanel.add(filterCategoryField);

        filterPanel.add(new JLabel("Severity:"));
        filterSeverityComboBox = new JComboBox<>(new String[]{"All", "Low", "Medium", "High"});
        filterPanel.add(filterSeverityComboBox);

        filterButton = new JButton("Filter");
        filterPanel.add(filterButton);

        add(filterPanel, BorderLayout.NORTH);

        // Create buttons for resolving complaints
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new FlowLayout());

        markResolvedButton = new JButton("Mark as Resolved");
        markInProgressButton = new JButton("Mark as In Progress");

        buttonsPanel.add(markResolvedButton);
        buttonsPanel.add(markInProgressButton);

        add(buttonsPanel, BorderLayout.SOUTH);

        // Create statistics panel
        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new GridLayout(4, 2));

        statsPanel.add(new JLabel("Total Complaints:"));
        totalComplaintsLabel = new JLabel("0");
        statsPanel.add(totalComplaintsLabel);

        statsPanel.add(new JLabel("Resolved Complaints:"));
        resolvedComplaintsLabel = new JLabel("0");
        statsPanel.add(resolvedComplaintsLabel);

        statsPanel.add(new JLabel("Pending Complaints:"));
        pendingComplaintsLabel = new JLabel("0");
        statsPanel.add(pendingComplaintsLabel);

        statsPanel.add(new JLabel("In Progress Complaints:"));
        inProgressComplaintsLabel = new JLabel("0");
        statsPanel.add(inProgressComplaintsLabel);

        add(statsPanel, BorderLayout.WEST);

        // Load complaints and statistics
        loadComplaints();
        loadStatistics();

        // Mark as Resolved
        markResolvedButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = complaintsTable.getSelectedRow();
                if (selectedRow != -1) {
                    int complaintId = (int) complaintsTable.getValueAt(selectedRow, 0);
                    ComplaintService.updateComplaintStatus(complaintId, "Resolved");  // Update status to "Resolved"
                    loadComplaints();
                    loadStatistics();
                } else {
                    JOptionPane.showMessageDialog(WardenDashboard.this, "Please select a complaint first.");
                }
            }
        });

        // Mark as In Progress
        markInProgressButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = complaintsTable.getSelectedRow();
                if (selectedRow != -1) {
                    int complaintId = (int) complaintsTable.getValueAt(selectedRow, 0);
                    ComplaintService.updateComplaintStatus(complaintId, "In Progress");  // Update status to "In Progress"
                    loadComplaints();
                    loadStatistics();
                } else {
                    JOptionPane.showMessageDialog(WardenDashboard.this, "Please select a complaint first.");
                }
            }
        });

        // Filter complaints
        filterButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String category = filterCategoryField.getText().trim();
                String severity = (String) filterSeverityComboBox.getSelectedItem();
                loadComplaints(category, severity);
            }
        });
    }

    // Load all complaints into the table
    private void loadComplaints() {
        List<Complaint> complaints = ComplaintService.getAllComplaints(); // Fetch all complaints for the warden
        DefaultTableModel model = (DefaultTableModel) complaintsTable.getModel();
        model.setRowCount(0); // Clear existing rows
        for (Complaint complaint : complaints) {
            model.addRow(new Object[]{
                    complaint.getComplaintId(),
                    complaint.getTitle(),
                    complaint.getCategory(),
                    complaint.getSeverity(),
                    complaint.getStatus(),
                    complaint.getCreatedAt()
            });
        }
    }

    // Load complaints based on filter criteria
    private void loadComplaints(String category, String severity) {
        List<Complaint> complaints = ComplaintService.getAllComplaints(); // Fetch all complaints for the warden
        DefaultTableModel model = (DefaultTableModel) complaintsTable.getModel();
        model.setRowCount(0); // Clear existing rows

        for (Complaint complaint : complaints) {
            if ((category.isEmpty() || complaint.getCategory().toLowerCase().contains(category.toLowerCase())) &&
                    (severity.equals("All") || complaint.getSeverity().equalsIgnoreCase(severity))) {
                model.addRow(new Object[]{
                        complaint.getComplaintId(),
                        complaint.getTitle(),
                        complaint.getCategory(),
                        complaint.getSeverity(),
                        complaint.getStatus(),
                        complaint.getCreatedAt()
                });
            }
        }
    }

    // Load statistics (total, resolved, pending, in-progress complaints)
    private void loadStatistics() {
        List<Complaint> complaints = ComplaintService.getAllComplaints(); // Fetch all complaints for the warden

        int total = complaints.size();
        int resolved = 0;
        int pending = 0;
        int inProgress = 0;

        for (Complaint complaint : complaints) {
            if ("Resolved".equals(complaint.getStatus())) {
                resolved++;
            } else if ("Pending".equals(complaint.getStatus())) {
                pending++;
            } else if ("In Progress".equals(complaint.getStatus())) {
                inProgress++;
            }
        }

        totalComplaintsLabel.setText(String.valueOf(total));
        resolvedComplaintsLabel.setText(String.valueOf(resolved));
        pendingComplaintsLabel.setText(String.valueOf(pending));
        inProgressComplaintsLabel.setText(String.valueOf(inProgress));  // Updated
    }
}
