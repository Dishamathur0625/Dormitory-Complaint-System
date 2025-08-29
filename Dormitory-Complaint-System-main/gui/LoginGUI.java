package gui;

import models.User;
import services.AuthService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginGUI extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton, signupRedirectButton;

    public LoginGUI() {
        setTitle("User Login");
        setSize(350, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 2, 10, 10));

        // Components
        add(new JLabel("Email:"));
        emailField = new JTextField();
        add(emailField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        add(passwordField);

        loginButton = new JButton("Login");
        signupRedirectButton = new JButton("Go to Signup");

        add(loginButton);
        add(signupRedirectButton);

        // Login Button Action
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String email = emailField.getText().trim();
                String password = new String(passwordField.getPassword());

                User user = AuthService.loginUser(email, password);

                if (user != null) {
                    JOptionPane.showMessageDialog(null, "Login Successful!");

                    dispose(); // close login window

                    // Redirect based on role
                    if (user.getRole().equalsIgnoreCase("Student")) {
                        new StudentDashboard(user).setVisible(true); // ✅
                    } else if (user.getRole().equalsIgnoreCase("Warden")) {
                        new WardenDashboard(user).setVisible(true); // ✅
                    } else {
                        JOptionPane.showMessageDialog(null, "Invalid user role.");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid credentials. Try again.");
                }
            }
        });

        // Signup redirect
        signupRedirectButton.addActionListener(e -> {
            dispose();
            new SignupGUI(); // Open the Signup GUI
        });

        setVisible(true);
    }
}
