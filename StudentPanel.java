import javax.swing.*;
import java.awt.*;

public class StudentPanel extends JPanel {
    private JFrame frame;

    public StudentPanel(JFrame frame) {
        this.frame = frame;
        setBackground(new Color(255, 245, 230)); // Light cream background
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Title
        JLabel title = new JLabel("🎓 Student Submission", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 34));
        title.setForeground(new Color(255, 102, 0)); // Bright orange
        add(title, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 15, 20));
        formPanel.setBackground(new Color(255, 255, 200)); // Light yellow
        formPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(255, 140, 0), 2),
                "Enter Your Research Details",
                0, 0, new Font("Arial", Font.BOLD, 18), new Color(200, 80, 0)
        ));

        formPanel.add(createLabel("Research Title:"));
        JTextField titleField = new JTextField(30);
        formPanel.add(titleField);

        formPanel.add(createLabel("Abstract:"));
        JTextArea abstractArea = new JTextArea(6, 30);
        abstractArea.setLineWrap(true);
        abstractArea.setWrapStyleWord(true);
        JScrollPane abstractScroll = new JScrollPane(abstractArea);
        formPanel.add(abstractScroll);

        formPanel.add(createLabel("Supervisor Name:"));
        JTextField supervisorField = new JTextField();
        formPanel.add(supervisorField);

        formPanel.add(createLabel("Presentation Type:"));
        // Fixed: Ensure the JComboBox uses the PresentationType Enum directly
        JComboBox<PresentationType> typeCombo = new JComboBox<>(PresentationType.values());
        typeCombo.setFont(new Font("Arial", Font.PLAIN, 18));
        typeCombo.setBackground(Color.WHITE);
        formPanel.add(typeCombo);

        formPanel.add(createLabel("File Path (Slides/Poster):"));
        JTextField fileField = new JTextField();
        fileField.setToolTipText("Enter full path to your PDF/PPT/Poster file");
        formPanel.add(fileField);

        add(formPanel, BorderLayout.CENTER);

        // Bottom Panel: Submit + Logout
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 15));
        bottomPanel.setBackground(new Color(255, 245, 230));

        JButton submitButton = new JButton("📤 Submit ");
        submitButton.setBackground(new Color(0, 153, 76)); // Green
        submitButton.setForeground(Color.WHITE);
        submitButton.setFont(new Font("Arial", Font.BOLD, 22));
        submitButton.setPreferredSize(new Dimension(280, 55));

        submitButton.addActionListener(e -> {
            String researchTitle = titleField.getText().trim();
            String abstractText = abstractArea.getText().trim();
            String supervisor = supervisorField.getText().trim();
            String filePath = fileField.getText().trim();

            if (researchTitle.isEmpty() || abstractText.isEmpty() || supervisor.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "⚠️ Please fill in Title, Abstract, and Supervisor!",
                        "Missing Fields", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // FIXED: Get the specific user who logged in, not just the last person in the list
            User currentUser = SeminarManagementSystem.loggedInUser;

            if (currentUser == null || !(currentUser instanceof Student)) {
                JOptionPane.showMessageDialog(frame, "Error: Current user is not a Student session!", 
                        "Auth Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Student student = (Student) currentUser;

            // Create submission - (PresentationType) cast ensures the enum is passed correctly
            Submission submission = new Submission(student, researchTitle, abstractText, supervisor,
                    (PresentationType) typeCombo.getSelectedItem());

            if (!filePath.isEmpty()) {
                submission.uploadMaterials(filePath);
            }

            // Save data
            SeminarManagementSystem.submissions.add(submission);
            FileManager.saveSubmission(submission);

            // Success message
            JOptionPane.showMessageDialog(frame,
                    "🎉 Registration Submitted Successfully!\n\n" +
                    "Title: " + researchTitle + "\n" +
                    "Type: " + typeCombo.getSelectedItem() + "\n" +
                    "Submission ID: " + (SeminarManagementSystem.submissions.size() - 1),
                    "Success!", JOptionPane.INFORMATION_MESSAGE);

            // Clear the form for the next submission
            titleField.setText("");
            abstractArea.setText("");
            supervisorField.setText("");
            fileField.setText("");
            typeCombo.setSelectedIndex(0);
        });

        JButton logoutBtn = new JButton("🚪 Logout");
        logoutBtn.setBackground(new Color(220, 20, 60)); // Red
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 20));
        logoutBtn.setPreferredSize(new Dimension(180, 55));

        logoutBtn.addActionListener(e -> {
            // FIXED: Clear the session upon logout
            SeminarManagementSystem.loggedInUser = null;
            
            CardLayout cl = (CardLayout) frame.getContentPane().getLayout();
            cl.show(frame.getContentPane(), "RoleSelection");
            JOptionPane.showMessageDialog(frame, "👋 Student logged out successfully!",
                    "Logout", JOptionPane.INFORMATION_MESSAGE);
        });

        bottomPanel.add(submitButton);
        bottomPanel.add(logoutBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 18));
        label.setForeground(new Color(0, 70, 140)); // Deep blue
        return label;
    }
}