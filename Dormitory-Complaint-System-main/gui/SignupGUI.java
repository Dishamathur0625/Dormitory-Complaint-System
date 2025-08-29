package gui;

import models.User;
import services.AuthService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SignupGUI extends JFrame {
    private JTextField nameField, emailField, phoneField, dormIdField, roomNoField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    private JButton signupButton, loginRedirectButton;

    public SignupGUI() {
        setTitle("User Signup");
        setSize(400, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(9, 2, 10, 10));

        // Components
        add(new JLabel("Name:"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Email:"));
        emailField = new JTextField();
        add(emailField);

        add(new JLabel("Phone:"));
        phoneField = new JTextField();
        add(phoneField);

        add(new JLabel("Role:"));
        roleCombo = new JComboBox<>(new String[]{"Student", "Warden"});
        add(roleCombo);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        add(new JLabel("Dorm ID:"));
        dormIdField = new JTextField();
        add(dormIdField);

        add(new JLabel("Room No:"));
        roomNoField = new JTextField();
        add(roomNoField);

        signupButton = new JButton("Sign Up");
        loginRedirectButton = new JButton("Go to Login");

        add(signupButton);
        add(loginRedirectButton);

        // Signup Button Logic
        signupButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                String role = roleCombo.getSelectedItem().toString();
                String password = new String(passwordField.getPassword());
                int dormId = Integer.parseInt(dormIdField.getText().trim());
                String roomNo = roomNoField.getText().trim();

                // Validate input fields
                if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || role.isEmpty() || password.isEmpty() ||
                        dormIdField.getText().isEmpty() || roomNo.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please fill all fields.");
                    return;
                }

                User user = new User(name, email, role, password, phone, dormId, roomNo);

                boolean success = AuthService.registerUser(user);

                if (success) {
                    JOptionPane.showMessageDialog(null, "Signup successful! Please login.");
                    dispose();
                    new LoginGUI(); // open login GUI
                } else {
                    JOptionPane.showMessageDialog(null, "Signup failed. Please try again.");
                }
            }
        });

        // Go to login
        loginRedirectButton.addActionListener(e -> {
            dispose();
            new LoginGUI();
        });

        setVisible(true);
    }
}
