import javax.swing.*;
import java.awt.*;

public class EvaluatorPanel extends JPanel {
    private JFrame frame;

    public EvaluatorPanel(JFrame frame) {
        this.frame = frame;
        setBackground(new Color(230, 255, 230)); // Light green
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Title
        JLabel title = new JLabel("👨‍⚖️ Evaluator Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 32));
        title.setForeground(new Color(0, 128, 0));
        add(title, BorderLayout.NORTH);

        // Form Panel
        JPanel form = new JPanel(new GridLayout(8, 2, 10, 15));
        form.setBackground(new Color(200, 255, 200));
        form.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 100, 0), 2),
            "Evaluate Presentation",
            0, 0, new Font("Arial", Font.BOLD, 16), new Color(0, 100, 0)
        ));

        JTextField[] scoreFields = new JTextField[4];
        String[] rubrics = {"Problem Clarity (1-10)", "Methodology (1-10)", "Results (1-10)", "Presentation (1-10)"};

        form.add(createBoldLabel("Submission ID to Evaluate:"));
        JTextField idField = new JTextField();
        form.add(idField);

        for (int i = 0; i < 4; i++) {
            form.add(createBoldLabel(rubrics[i] + ":"));
            scoreFields[i] = new JTextField();
            form.add(scoreFields[i]);
        }

        form.add(createBoldLabel("Comments:"));
        JTextArea commentsArea = new JTextArea(4, 20);
        commentsArea.setLineWrap(true);
        commentsArea.setWrapStyleWord(true);
        form.add(new JScrollPane(commentsArea));

        add(form, BorderLayout.CENTER);

        // Bottom Panel: Evaluation Button + Logout Button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        bottomPanel.setBackground(new Color(230, 255, 230));

        JButton evalButton = new JButton("✅ Submit Evaluation");
        evalButton.setBackground(new Color(0, 102, 204));
        evalButton.setForeground(Color.WHITE);
        evalButton.setFont(new Font("Arial", Font.BOLD, 20));
        evalButton.setPreferredSize(new Dimension(250, 50));

        evalButton.addActionListener(e -> {
            try {
                // Validate Submission ID
                String idText = idField.getText().trim();
                if (idText.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please enter a Submission ID!");
                    return;
                }
                
                int subId = Integer.parseInt(idText);
                if (subId < 0 || subId >= SeminarManagementSystem.submissions.size()) {
                    JOptionPane.showMessageDialog(frame, "Invalid Submission ID! Current valid range: 0 to " + (SeminarManagementSystem.submissions.size() - 1));
                    return;
                }
                Submission sub = SeminarManagementSystem.submissions.get(subId);

                // Validate scores
                for (JTextField field : scoreFields) {
                    String scoreText = field.getText().trim();
                    if (scoreText.isEmpty()) {
                        JOptionPane.showMessageDialog(frame, "All score fields must be filled!");
                        return;
                    }
                    int score = Integer.parseInt(scoreText);
                    if (score < 1 || score > 10) {
                        JOptionPane.showMessageDialog(frame, "Scores must be between 1 and 10!");
                        return;
                    }
                }

                // FIXED: Use the global session variable instead of the last user in list
                User currentUser = SeminarManagementSystem.loggedInUser;
                
                if (currentUser == null || !(currentUser instanceof Evaluator)) {
                    JOptionPane.showMessageDialog(frame, "Error: Current user is not an Evaluator session!", 
                                                  "Auth Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Evaluator evaluator = (Evaluator) currentUser;

                // Create and save evaluation
                Evaluation eval = new Evaluation(sub, evaluator,
                        Integer.parseInt(scoreFields[0].getText().trim()),
                        Integer.parseInt(scoreFields[1].getText().trim()),
                        Integer.parseInt(scoreFields[2].getText().trim()),
                        Integer.parseInt(scoreFields[3].getText().trim()),
                        commentsArea.getText());

                SeminarManagementSystem.evaluations.add(eval);
                FileManager.saveEvaluation(eval, "Evaluations.txt");

                JOptionPane.showMessageDialog(frame, 
                    "🎯 Evaluation Submitted Successfully!\nAverage Score: " + String.format("%.2f", eval.getAverageScore()),
                    "Success", JOptionPane.INFORMATION_MESSAGE);

                // Clear the form
                idField.setText("");
                for (JTextField field : scoreFields) field.setText("");
                commentsArea.setText("");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "⚠️ Please enter valid numbers (1-10) for scores and a valid ID!", 
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton logoutBtn = new JButton("🚪 Logout");
        logoutBtn.setBackground(new Color(220, 20, 60));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 18));
        logoutBtn.setPreferredSize(new Dimension(150, 50));

        logoutBtn.addActionListener(e -> {
            // Clear the session on logout
            SeminarManagementSystem.loggedInUser = null;
            
            CardLayout cl = (CardLayout) frame.getContentPane().getLayout();
            cl.show(frame.getContentPane(), "RoleSelection");
            JOptionPane.showMessageDialog(frame, "👋 Logged out successfully!", "Logout", JOptionPane.INFORMATION_MESSAGE);
        });

        bottomPanel.add(evalButton);
        bottomPanel.add(logoutBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JLabel createBoldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setForeground(new Color(0, 100, 0));
        return label;
    }
}