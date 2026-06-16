import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SeminarManagementSystem {
    public static List<User> users = new ArrayList<>();
    public static List<Submission> submissions = new ArrayList<>();
    public static List<Session> sessions = new ArrayList<>();
    public static List<Evaluation> evaluations = new ArrayList<>();
    public static List<Award> awards = new ArrayList<>();
    public static User loggedInUser; // Add this line

    public static void main(String[] args) {
        // Load all data from TXT files on startup (persistence!)
        users = FileManager.loadUsers();
        submissions = FileManager.loadSubmissions();
        sessions = FileManager.loadSessions();
        evaluations = FileManager.loadEvaluations();
        awards = FileManager.loadAwards();

        // Optional: Print loaded data for debugging (remove later)
        System.out.println("Loaded " + users.size() + " users from users.txt");
        System.out.println("Loaded " + submissions.size() + " submissions from submissions.txt");

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Seminar Management System");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLayout(new CardLayout());

            // Role Selection Panel
            RoleSelectionPanel rolePanel = new RoleSelectionPanel(frame);
            frame.add(rolePanel, "RoleSelection");

            // Student Panel
            StudentPanel studentPanel = new StudentPanel(frame);
            frame.add(studentPanel, "Student");

            // Evaluator Panel
            EvaluatorPanel evaluatorPanel = new EvaluatorPanel(frame);
            frame.add(evaluatorPanel, "Evaluator");

            // Coordinator Panel
            CoordinatorPanel coordinatorPanel = new CoordinatorPanel(frame);
            frame.add(coordinatorPanel, "Coordinator");

            CardLayout cl = (CardLayout) frame.getContentPane().getLayout();
            cl.show(frame.getContentPane(), "RoleSelection");

            frame.setVisible(true);
        });
    }
}