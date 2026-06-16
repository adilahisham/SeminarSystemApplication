import javax.swing.*;
import java.awt.*;
import java.util.Comparator;

public class CoordinatorPanel extends JPanel {
    private JFrame frame;

    public CoordinatorPanel(JFrame frame) {
        this.frame = frame;
        setBackground(new Color(255, 230, 255)); // Soft lavender
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Title
        JLabel title = new JLabel("🧑‍💼 Coordinator Control Panel", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(new Color(153, 0, 153));
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 16));

        // ==================== Session Management Tab ====================
        JPanel sessionTab = new JPanel(new GridLayout(12, 2, 10, 10));
        sessionTab.setBackground(new Color(255, 220, 255));
        sessionTab.setBorder(BorderFactory.createTitledBorder("Create & Manage Sessions"));

        sessionTab.add(createBoldLabel("Date (e.g., 2026-03-15):"));
        JTextField dateField = new JTextField();
        sessionTab.add(dateField);

        sessionTab.add(createBoldLabel("Venue:"));
        JTextField venueField = new JTextField();
        sessionTab.add(venueField);

        sessionTab.add(createBoldLabel("Session Type (Oral/Poster):"));
        String[] types = {"Oral", "Poster"};
        JComboBox<String> typeBox = new JComboBox<>(types);
        sessionTab.add(typeBox);

        JButton createBtn = createStyledButton("📅 Create New Session", new Color(102, 0, 204));
        createBtn.addActionListener(e -> {
            // AUTH CHECK: Ensure only a Coordinator session can create sessions
            if (!isCoordinatorLoggedIn()) return;

            if (dateField.getText().trim().isEmpty() || venueField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill all fields!");
                return;
            }
            Session newSession = new Session(
                dateField.getText().trim(), 
                venueField.getText().trim(), 
                (String) typeBox.getSelectedItem()
            );
            SeminarManagementSystem.sessions.add(newSession);
            FileManager.saveSession(newSession); 
            JOptionPane.showMessageDialog(frame, "Session Created Successfully!");
            
            dateField.setText("");
            venueField.setText("");
            typeBox.setSelectedIndex(0);
        });
        sessionTab.add(createBtn);
        sessionTab.add(new JLabel()); // spacer

        // Assignment Section
        sessionTab.add(createBoldLabel("Assign to Session (Index):"));
        JComboBox<Integer> sessionIdBox = new JComboBox<>();
        // Dynamically update this would be better, but keeping current logic:
        for (int i = 0; i < 50; i++) { 
            sessionIdBox.addItem(i);
        }
        sessionTab.add(sessionIdBox);

        sessionTab.add(createBoldLabel("Presenter Names (comma-separated):"));
        JTextField presentersField = new JTextField();
        sessionTab.add(presentersField);

        sessionTab.add(createBoldLabel("Evaluator Names (comma-separated):"));
        JTextField evaluatorsField = new JTextField();
        sessionTab.add(evaluatorsField);

        JButton assignBtn = createStyledButton("👥 Assign Users", new Color(0, 153, 204));
        assignBtn.addActionListener(e -> {
            if (isCoordinatorLoggedIn()) {
                assignToSession(sessionIdBox, presentersField, evaluatorsField);
            }
        });
        sessionTab.add(assignBtn);
        sessionTab.add(new JLabel()); // spacer

        tabs.addTab("Sessions", sessionTab);

        // ==================== Reports Tab ====================
        JPanel reportTab = new JPanel(new GridLayout(5, 1, 10, 20));
        reportTab.setBackground(new Color(255, 220, 255));
        reportTab.setBorder(BorderFactory.createTitledBorder("Generate Reports & Awards"));

        JButton scheduleReportBtn = createStyledButton("Generate Schedule Report", new Color(0, 128, 0));
        scheduleReportBtn.addActionListener(e -> ReportGenerator.generateScheduleReport(SeminarManagementSystem.sessions));
        reportTab.add(scheduleReportBtn);

        JButton evalReportBtn = createStyledButton("Generate Evaluation Report", new Color(0, 128, 0));
        evalReportBtn.addActionListener(e -> ReportGenerator.generateEvaluationReport(SeminarManagementSystem.evaluations));
        reportTab.add(evalReportBtn);

        JButton awardBtn = createStyledButton("Compute & Announce Awards", new Color(0, 128, 0));
        awardBtn.addActionListener(e -> {
            if (isCoordinatorLoggedIn()) computeAndAnnounceAwards();
        });
        reportTab.add(awardBtn);

        JButton awardReportBtn = createStyledButton("Generate Award Report", new Color(0, 128, 0));
        awardReportBtn.addActionListener(e -> ReportGenerator.generateAwardReport(SeminarManagementSystem.awards));
        reportTab.add(awardReportBtn);

        tabs.addTab("Reports & Awards", reportTab);

        add(tabs, BorderLayout.CENTER);

        // Logout Button
        JButton logoutBtn = createStyledButton("🚪 Logout", new Color(220, 20, 60));
        logoutBtn.addActionListener(e -> {
            // Clear Session
            SeminarManagementSystem.loggedInUser = null;
            
            CardLayout cl = (CardLayout) frame.getContentPane().getLayout();
            cl.show(frame.getContentPane(), "RoleSelection");
            JOptionPane.showMessageDialog(frame, "Logged out successfully!");
        });
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(logoutBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    // --- Utility Methods ---

    /**
     * Centralized Authentication Check
     */
    private boolean isCoordinatorLoggedIn() {
        User currentUser = SeminarManagementSystem.loggedInUser;
        if (currentUser == null || !(currentUser instanceof Coordinator)) {
            JOptionPane.showMessageDialog(frame, "Error: Current user is not a Coordinator session!", 
                                          "Auth Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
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

    private void assignToSession(JComboBox<Integer> sessionIdBox, JTextField presentersField, JTextField evaluatorsField) {
    int sessionId = (Integer) sessionIdBox.getSelectedItem();
    
    if (sessionId < 0 || sessionId >= SeminarManagementSystem.sessions.size()) {
        JOptionPane.showMessageDialog(frame, "Invalid Session ID!");
        return;
    }

    Session session = SeminarManagementSystem.sessions.get(sessionId);

    // Assign Presenters by Username
    String[] presenterInputs = presentersField.getText().split(",");
    for (String input : presenterInputs) {
        String username = input.trim();
        SeminarManagementSystem.users.stream()
            .filter(u -> u instanceof Student && u.getUsername().equalsIgnoreCase(username))
            .findFirst()
            .ifPresent(u -> session.addPresenter((Student) u));
    }

    // Assign Evaluators by Username
    String[] evaluatorInputs = evaluatorsField.getText().split(",");
    for (String input : evaluatorInputs) {
        String username = input.trim();
        SeminarManagementSystem.users.stream()
            .filter(u -> u instanceof Evaluator && u.getUsername().equalsIgnoreCase(username))
            .findFirst()
            .ifPresent(u -> session.addEvaluator((Evaluator) u));
    }

    // Save the changes back to the file
    FileManager.saveAllSessions(SeminarManagementSystem.sessions);
    JOptionPane.showMessageDialog(frame, "Session " + sessionId + " updated and saved!");
}


    private void computeAndAnnounceAwards() {
        if (SeminarManagementSystem.evaluations.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No evaluations yet to compute awards!");
            return;
        }

        AwardManager awardManager = new AwardManager();
        Submission bestPoster = awardManager.computeBestPoster();
        Submission peoplesChoice = awardManager.computePeoplesChoice();

        StringBuilder message = new StringBuilder("🏆 Award Winners Announced!\n\n");
        
        if (bestPoster != null) {
            message.append("Best Poster Presentation: ")
                   .append(bestPoster.getStudent().getFullName()).append("\n");
            Award posterAward = new Award("Best Poster Presentation", bestPoster);
            SeminarManagementSystem.awards.add(posterAward);
            FileManager.saveAward(posterAward);
        }
        
        if (peoplesChoice != null) {
            message.append("People’s Choice Award: ")
                   .append(peoplesChoice.getStudent().getFullName()).append("\n");
            Award choiceAward = new Award("People’s Choice Award", peoplesChoice);
            SeminarManagementSystem.awards.add(choiceAward);
            FileManager.saveAward(choiceAward);
        }

        JOptionPane.showMessageDialog(frame, message.toString(), "Award Ceremony", JOptionPane.INFORMATION_MESSAGE);
    }
}