import java.io.*;
import java.util.List;

public class ReportGenerator {

    public static void generateScheduleReport(List<Session> sessions) {
        try (PrintWriter out = new PrintWriter(new FileWriter("ScheduleReport.txt"))) {
            out.println("=== SEMINAR SCHEDULE REPORT ===");
            for (Session s : sessions) {
                out.println("Session ID: " + s.getId());
                out.println("Date: " + s.getDate());
                out.println("Venue: " + s.getVenue());
                out.println("Type: " + s.getType());
                out.println("Presenters: " + s.getPresenters());
                out.println("Evaluators: " + s.getEvaluators());
                out.println("--------------------------------");
            }
            out.println("End of Schedule Report");
        } catch (IOException e) {
            System.err.println("Error writing report: " + e.getMessage());
        }
    }

    public static void generateEvaluationReport(List<Evaluation> evals) {
        try (PrintWriter out = new PrintWriter(new FileWriter("EvaluationReport.txt"))) {
            out.println("=== EVALUATION REPORT ===");
            for (Evaluation e : evals) {
                out.println("Submission: " + e.getSubmissionTitle());
                out.println("Presenter: " + e.getPresenterName());
                out.println("Evaluator: " + e.getEvaluatorName());
                out.println("Problem Clarity: " + e.getClarityScore());
                out.println("Methodology: " + e.getMethodologyScore());
                out.println("Results: " + e.getResultScore());
                out.println("Presentation: " + e.getPresentationScore());
                out.printf("Average Score: %.2f%n", e.calculateAverage());
                out.println("Comments: " + e.getComments());
                out.println("--------------------------------");
            }
            out.println("End of Evaluation Report");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
    // 1. USERS REPORT
    public static void generateUsersReport(List<User> users) {
        try (PrintWriter out = new PrintWriter(new FileWriter("UsersReport.txt"))) {
            out.println("=== REGISTERED USERS REPORT ===");
            for (User u : users) {
                out.println("Username:  " + u.getUsername());
                out.println("Full Name: " + u.getFullName());
                out.println("Role:      " + u.getRole());
                out.println("--------------------------------");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 2. AWARD CEREMONY REPORT
    public static void generateAwardReport(List<Award> awards) {
        try (PrintWriter out = new PrintWriter(new FileWriter("AwardReport.txt"))) {
            out.println("=== SEMINAR AWARD WINNERS ===");
            for (Award a : awards) {
                out.println("Award:  " + a.getAwardType());
                out.println("Winner: " + a.getWinnerName());
                out.println("--------------------------------");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 3. FULL SESSIONS REPORT
    public static void generateSessionsReport(List<Session> sessions) {
        try (PrintWriter out = new PrintWriter(new FileWriter("SessionsReport.txt"))) {
            out.println("=== COMPLETE SESSION SCHEDULE ===");
            for (Session s : sessions) {
                out.println("ID:    " + s.getId());
                out.println("Date:  " + s.getDate());
                out.println("Venue: " + s.getVenue());
                out.println("Type:  " + s.getType());
                out.println("--------------------------------");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 4. SUBMISSIONS REPORT
    public static void generateSubmissionsReport(List<Submission> submissions) {
        try (PrintWriter out = new PrintWriter(new FileWriter("SubmissionsReport.txt"))) {
            out.println("=== MANUSCRIPT SUBMISSIONS === ");
            for (Submission s : submissions) {
                out.println("Title:   " + s.getTitle());
                out.println("Student: " + s.getStudent().getFullName());
                // Make sure your Submission class has a getFormat() or getType() method!
                out.println("Format:  " + s.getPresentationType()); 
                out.println("--------------------------------");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
    