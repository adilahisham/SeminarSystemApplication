import javax.swing.*;
import java.awt.*;

public class RoleSelectionPanel extends JPanel {
    private JFrame frame;
    private boolean registerMode = false;

    // Fields
    private JTextField userField, nameField, emailField;
    private JPasswordField passField;
    private JComboBox<RoleType> roleCombo;

    // Labels for dynamic visibility
    private JLabel titleLabel;
    private JLabel fullNameLabel, emailLabel, roleLabel;

    // Buttons
    private JButton loginButton, registerButton, backButton;

    public RoleSelectionPanel(JFrame frame) {
        this.frame = frame;
        setBackground(new Color(173, 216, 238)); // Soft light blue
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        // Dynamic Title
        titleLabel = new JLabel("Seminar Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(0, 51, 102));
        add(titleLabel, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;

        // Username
        add(createBoldLabel("Username:"), gbc);
        gbc.gridx = 1;
        userField = new JTextField(20);
        add(userField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy++;
        add(createBoldLabel("Password:"), gbc);
        gbc.gridx = 1;
        passField = new JPasswordField(20);
        add(passField, gbc);

        // Full Name (hidden initially)
        gbc.gridx = 0;
        gbc.gridy++;
        fullNameLabel = createBoldLabel("Full Name:");
        add(fullNameLabel, gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        add(nameField, gbc);
        fullNameLabel.setVisible(false);
        nameField.setVisible(false);

        // Email (hidden initially)
        gbc.gridx = 0;
        gbc.gridy++;
        emailLabel = createBoldLabel("Email:");
        add(emailLabel, gbc);
        gbc.gridx = 1;
        emailField = new JTextField(20);
        add(emailField, gbc);
        emailLabel.setVisible(false);
        emailField.setVisible(false);

        // Role (hidden initially)
        gbc.gridx = 0;
        gbc.gridy++;
        roleLabel = createBoldLabel("Role:");
        add(roleLabel, gbc);
        gbc.gridx = 1;
        roleCombo = new JComboBox<>(RoleType.values());
        add(roleCombo, gbc);
        roleLabel.setVisible(false);
        roleCombo.setVisible(false);

        // Buttons Panel
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);

        loginButton = createStyledButton("🔐 Login", new Color(0, 153, 76));
        loginButton.addActionListener(e -> performLogin());
        buttonPanel.add(loginButton);

        registerButton = createStyledButton("📝 Register", new Color(30, 144, 255));
        registerButton.addActionListener(e -> performRegister());
        buttonPanel.add(registerButton);

        backButton = createStyledButton("← Back to Login", new Color(100, 149, 237));
        backButton.addActionListener(e -> switchToLoginMode());
        backButton.setVisible(false);
        buttonPanel.add(backButton);

        add(buttonPanel, gbc);

        // Logout button
        gbc.gridy++;
        gbc.gridwidth = 2;
        JButton logoutButton = createStyledButton("🚪 Logout", new Color(220, 20, 60));
        logoutButton.addActionListener(e -> logout());
        add(logoutButton, gbc);

        switchToLoginMode();
    }

    private void performLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Username and password are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 1. Find the specific user that matches credentials
        User user = findUserByUsernameAndPassword(username, password);

        if (user != null) {
            // 2. CRITICAL: Assign the user who actually logged in to the session
            SeminarManagementSystem.loggedInUser = user;

            // 3. Navigate
            switchToUserPanel(user.getRole());
            JOptionPane.showMessageDialog(frame, "Welcome back, " + user.getFullName() + "!",
                    "Login Successful", JOptionPane.INFORMATION_MESSAGE);
            clearAllFields();
        } else {
            JOptionPane.showMessageDialog(frame, "Invalid username or password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performRegister() {
        if (!registerMode) {
            switchToRegisterMode();
            return;
        }

        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();
        String fullName = nameField.getText().trim();
        String email = emailField.getText().trim();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (findUserByUsername(username) != null) {
            JOptionPane.showMessageDialog(frame, "Username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        RoleType selectedRole = (RoleType) roleCombo.getSelectedItem();
        User newUser = createUser(username, password, fullName, email, selectedRole);

        // Save User
        SeminarManagementSystem.users.add(newUser);
        FileManager.saveUser(newUser);

        // Set session automatically after registration
        SeminarManagementSystem.loggedInUser = newUser;

        JOptionPane.showMessageDialog(frame, "Registration successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
        
        clearAllFields();
        switchToUserPanel(selectedRole);
    }

    private void switchToRegisterMode() {
        registerMode = true;
        titleLabel.setText("Register");
        fullNameLabel.setVisible(true);
        nameField.setVisible(true);
        emailLabel.setVisible(true);
        emailField.setVisible(true);
        roleLabel.setVisible(true);
        roleCombo.setVisible(true);
        loginButton.setVisible(false);
        backButton.setVisible(true);
        registerButton.setText("📝 Complete Registration");
    }

    private void switchToLoginMode() {
        registerMode = false;
        titleLabel.setText("Login");
        fullNameLabel.setVisible(false);
        nameField.setVisible(false);
        emailLabel.setVisible(false);
        emailField.setVisible(false);
        roleLabel.setVisible(false);
        roleCombo.setVisible(false);
        loginButton.setVisible(true);
        backButton.setVisible(false);
        registerButton.setText("📝 Register");
    }

    private void logout() {
        SeminarManagementSystem.loggedInUser = null; // Clear session
        switchToLoginMode();
        clearAllFields();
    }

    private void clearAllFields() {
        userField.setText("");
        passField.setText("");
        nameField.setText("");
        emailField.setText("");
        roleCombo.setSelectedIndex(0);
    }

    private User findUserByUsername(String username) {
        for (User u : SeminarManagementSystem.users) {
            if (u.getUsername().equalsIgnoreCase(username)) return u;
        }
        return null;
    }

    private User findUserByUsernameAndPassword(String username, String password) {
        for (User u : SeminarManagementSystem.users) {
            if (u.getUsername().equals(username) && u.login(password)) return u;
        }
        return null;
    }

    private void switchToUserPanel(RoleType role) {
        String panelName = switch (role) {
            case STUDENT -> "Student";
            case EVALUATOR -> "Evaluator";
            case COORDINATOR -> "Coordinator";
            default -> "RoleSelection";
        };

        CardLayout cl = (CardLayout) frame.getContentPane().getLayout();
        cl.show(frame.getContentPane(), panelName);
    }

    private User createUser(String username, String password, String fullName, String email, RoleType role) {
        return switch (role) {
            case STUDENT -> new Student(username, password, fullName, email);
            case EVALUATOR -> new Evaluator(username, password, fullName, email);
            case COORDINATOR -> new Coordinator(username, password, fullName, email);
        };
    }

    private JLabel createBoldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 18));
        l.setForeground(new Color(0, 51, 102));
        return l;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 18));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }
}