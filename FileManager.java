import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class FileManager {
    private static final String USERS_FILE = "users.txt";
    private static final String SUBMISSIONS_FILE = "submissions.txt";
    private static final String SESSIONS_FILE = "sessions.txt";
    private static final String EVALUATIONS_FILE = "evaluations.txt";
    private static final String AWARDS_FILE = "award.txt";

    public static List<User> loadUsers() {
        List<User> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            Map<String, String> currentUserData = new HashMap<>();
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    // End of user block → create User if data is complete
                    if (!currentUserData.isEmpty()) {
                        User user = createUserFromMap(currentUserData);
                        if (user != null) {
                            list.add(user);
                        }
                        currentUserData.clear();
                    }
                } else if (line.contains(":")) {
                    String[] parts = line.split(":", 2);
                    if (parts.length == 2) {
                        String key = parts[0].trim();
                        String value = parts[1].trim();
                        currentUserData.put(key, value);
                    }
                }
            }
            // Don't forget the last user (if no trailing blank line)
            if (!currentUserData.isEmpty()) {
                User user = createUserFromMap(currentUserData);
                if (user != null) {
                    list.add(user);
                }
            }
        } catch (FileNotFoundException e) {
            // File doesn't exist yet → return empty list
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
        return list;
    }

    public static void saveUser(User u) {
        // Optional: Check if user already exists to avoid duplicates
        // (You can add a loadUsers() check here, but for simplicity we append)

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(USERS_FILE, true))) {
            bw.write("Username: " + u.getUsername());
            bw.newLine();
            bw.write("Password: " + u.getPassword());
            bw.newLine();
            bw.write("Full Name: " + u.getFullName());
            bw.newLine();
            bw.write("Email: " + u.getEmail());
            bw.newLine();
            bw.write("Role: " + u.getRole().name());
            bw.newLine();
            bw.newLine(); // Blank line to separate users
            bw.flush();
        } catch (IOException e) {
            System.err.println("Error saving user: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static User createUserFromMap(Map<String, String> data) {
        String username = data.get("Username");
        String password = data.get("Password");
        String fullName = data.get("Full Name");
        String email = data.get("Email");
        String roleStr = data.get("Role");

        if (username == null || password == null || fullName == null || email == null || roleStr == null) {
            System.err.println("Incomplete user data: " + data);
            return null;
        }

        try {
            RoleType role = RoleType.valueOf(roleStr);
            return switch (role) {
                case STUDENT -> new Student(username, password, fullName, email);
                case EVALUATOR -> new Evaluator(username, password, fullName, email);
                case COORDINATOR -> new Coordinator(username, password, fullName, email);
            };
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid role: " + roleStr);
            return null;
        }
    }

    public static List<Submission> loadSubmissions() {
        List<Submission> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(SUBMISSIONS_FILE))) {
            String line;
            Map<String, String> currentData = new HashMap<>();
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    // End of block → create Submission
                    if (!currentData.isEmpty()) {
                        Submission sub = createSubmissionFromMap(currentData);
                        if (sub != null) {
                            list.add(sub);
                        }
                        currentData.clear();
                    }
                } else if (line.contains(":")) {
                    String[] parts = line.split(":", 2);
                    if (parts.length == 2) {
                        String key = parts[0].trim();
                        String value = parts[1].trim();
                        currentData.put(key, value);
                    }
                }
            }
            // Last block if no trailing blank line
            if (!currentData.isEmpty()) {
                Submission sub = createSubmissionFromMap(currentData);
                if (sub != null) {
                    list.add(sub);
                }
            }
        } catch (FileNotFoundException e) {
            // File doesn't exist → empty list
        } catch (IOException e) {
            System.err.println("Error loading submissions: " + e.getMessage());
        }
        return list;
    }

    /**
     * Saves a submission in formal block format (appends).
     */
    public static void saveSubmission(Submission sub) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SUBMISSIONS_FILE, true))) {
            bw.write("Student Username: " + sub.getStudent().getUsername());
            bw.newLine();
            bw.write("Research Title: " + sub.getResearchTitle());
            bw.newLine();
            bw.write("Abstract Text: " + sub.getAbstractText());
            bw.newLine();
            bw.write("Supervisor Name: " + sub.getSupervisorName());
            bw.newLine();
            bw.write("Presentation Type: " + sub.getPresentationType());
            bw.newLine();
            bw.write("File Path: " + (sub.getFilePath() != null ? sub.getFilePath() : ""));
            bw.newLine();
            bw.newLine(); // Blank line separator
            bw.flush();
        } catch (IOException e) {
            System.err.println("Error saving submission: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Submission createSubmissionFromMap(Map<String, String> data) {
        String studentUsername = data.get("Student Username");
        String researchTitle = data.get("Research Title");
        String abstractText = data.get("Abstract Text");
        String supervisorName = data.get("Supervisor Name");
        String presentationTypeStr = data.get("Presentation Type");
        String filePath = data.get("File Path");

        if (studentUsername == null || researchTitle == null || abstractText == null ||
            supervisorName == null || presentationTypeStr == null) {
            System.err.println("Incomplete submission data: " + data);
            return null;
        }

        // Lookup student by username
        User u = SeminarManagementSystem.users.stream()
                .filter(user -> user.getUsername().equals(studentUsername) && user instanceof Student)
                .findFirst().orElse(null);

        if (!(u instanceof Student student)) {
            System.err.println("Student not found or invalid type: " + studentUsername);
            return null;
        }

        try {
            PresentationType type = PresentationType.valueOf(presentationTypeStr);
            Submission sub = new Submission(student, researchTitle, abstractText, supervisorName, type);
            if (filePath != null && !filePath.isEmpty()) {
                sub.uploadMaterials(filePath);
            }
            return sub;
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid presentation type: " + presentationTypeStr);
            return null;
        }
    }

    public static List<Session> loadSessions() {
        List<Session> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(SESSIONS_FILE))) {
            String line;
            Map<String, String> currentData = new HashMap<>();
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    // End of block → create Session
                    if (!currentData.isEmpty()) {
                        Session s = createSessionFromMap(currentData);
                        if (s != null) {
                            list.add(s);
                        }
                        currentData.clear();
                    }
                } else if (line.contains(":")) {
                    String[] parts = line.split(":", 2);
                    if (parts.length == 2) {
                        String key = parts[0].trim();
                        String value = parts[1].trim();
                        currentData.put(key, value);
                    }
                }
            }
            // Last block
            if (!currentData.isEmpty()) {
                Session s = createSessionFromMap(currentData);
                if (s != null) {
                    list.add(s);
                }
            }
        } catch (FileNotFoundException e) {
            // No file → empty
        } catch (IOException e) {
            System.err.println("Error loading sessions: " + e.getMessage());
        }
        return list;
    }

    /**
     * Saves a session in formal block format (appends).
     * Note: Assumes Session has getType() returning String or null.
     */
    public static void saveSession(Session s) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SESSIONS_FILE, true))) {
            bw.write("Session ID: " + s.getId());
            bw.newLine();
            bw.write("Date: " + s.getDate());
            bw.newLine();
            bw.write("Venue: " + s.getVenue());
            bw.newLine();
            // Type (if your Session has getType())
            bw.write("Type: " + (s.getType() != null ? s.getType() : "N/A"));
            bw.newLine();

            // Presenters usernames comma-separated
            String presentersUsernames = s.getPresenters() == null || s.getPresenters().isEmpty()
                    ? ""
                    : s.getPresenters().stream()
                        .map(Student::getUsername)
                        .collect(Collectors.joining(","));
            bw.write("Presenters Usernames: " + presentersUsernames);
            bw.newLine();

            // Evaluators usernames comma-separated
            String evaluatorsUsernames = s.getEvaluators() == null || s.getEvaluators().isEmpty()
                    ? ""
                    : s.getEvaluators().stream()
                        .map(Evaluator::getUsername)
                        .collect(Collectors.joining(","));
            bw.write("Evaluators Usernames: " + evaluatorsUsernames);
            bw.newLine();

            bw.newLine(); // Blank line separator
            bw.flush();
        } catch (IOException e) {
            System.err.println("Error saving session: " + e.getMessage());
            e.printStackTrace();
        }
    }

public static void saveAllSessions(List<Session> sessions) {
    try (PrintWriter writer = new PrintWriter(new FileWriter("Sessions.txt", false))) { // 'false' overwrites the file
        for (Session s : sessions) {
            // This format must match how your ReportGenerator reads the file
            writer.println("Session ID: " + sessions.indexOf(s));
            writer.println("Date: " + s.getDate());
            writer.println("Venue: " + s.getVenue());
            writer.println("Type: " + s.getType());
            
            // Join presenter names with commas
            String presenters = s.getPresenters().stream()
                                 .map(User::getFullName)
                                 .reduce((a, b) -> a + ", " + b).orElse("");
            writer.println("Presenters: " + presenters);
            
            String evaluators = s.getEvaluators().stream()
                                 .map(User::getFullName)
                                 .reduce((a, b) -> a + ", " + b).orElse("");
            writer.println("Evaluators: " + evaluators);
            writer.println("---------------------------");
        }
    } catch (IOException e) {
        System.out.println("Error saving all sessions: " + e.getMessage());
    }
}

    private static Session createSessionFromMap(Map<String, String> data) {
        String sessionId = data.get("Session ID");
        String date = data.get("Date");
        String venue = data.get("Venue");

        if (sessionId == null || date == null || venue == null) {
            System.err.println("Incomplete session data: " + data);
            return null;
        }

        Session s = new Session(sessionId, date, venue);

        // Optional: Set type if present
        String typeStr = data.get("Type");
        if (typeStr != null && !typeStr.equals("N/A")) {
            // Assuming Session has setType(String) or similar; add if needed
            // s.setType(typeStr);
        }

        // Presenters
        String presentersStr = data.get("Presenters Usernames");
        if (presentersStr != null && !presentersStr.isEmpty()) {
            String[] usernames = presentersStr.split(",");
            for (String un : usernames) {
                String trimmed = un.trim();
                if (trimmed.isEmpty()) continue;
                User u = SeminarManagementSystem.users.stream()
                        .filter(user -> user.getUsername().equals(trimmed) && user instanceof Student)
                        .findFirst().orElse(null);
                if (u instanceof Student student) {
                    s.addPresenter(student);
                } else {
                    System.err.println("Presenter not found or invalid type: " + trimmed);
                }
            }
        }

        // Evaluators
        String evaluatorsStr = data.get("Evaluators Usernames");
        if (evaluatorsStr != null && !evaluatorsStr.isEmpty()) {
            String[] usernames = evaluatorsStr.split(",");
            for (String un : usernames) {
                String trimmed = un.trim();
                if (trimmed.isEmpty()) continue;
                User u = SeminarManagementSystem.users.stream()
                        .filter(user -> user.getUsername().equals(trimmed) && user instanceof Evaluator)
                        .findFirst().orElse(null);
                if (u instanceof Evaluator evaluator) {
                    s.addEvaluator(evaluator);
                } else {
                    System.err.println("Evaluator not found or invalid type: " + trimmed);
                }
            }
        }

        return s;
    }

    public static void saveScheduleReport(List<Session> sessions, String filename) {
    try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
        writer.println("=== SEMINAR SCHEDULE REPORT ===");
        writer.println("Generated on: " + java.time.LocalDateTime.now()); // Optional: add timestamp for reference
        writer.println();

        for (Session s : sessions) {
            writer.println("Session ID: " + s.getId());
            writer.println("Date: " + s.getDate());
            writer.println("Venue: " + s.getVenue());
            writer.println("Type: " + (s.getType() != null ? s.getType() : "N/A"));

            // Presenters: collect full names
            List<Student> presenters = s.getPresenters();
            String presentersStr;
            if (presenters == null || presenters.isEmpty()) {
                presentersStr = "None";
            } else {
                presentersStr = presenters.stream()
                        .map(Student::getFullName)  // Assumes Student extends User and has getFullName()
                        .collect(Collectors.joining(", "));
            }
            writer.println("Presenters: " + presentersStr);

            // Evaluators: collect full names
            List<Evaluator> evaluators = s.getEvaluators();
            String evaluatorsStr;
            if (evaluators == null || evaluators.isEmpty()) {
                evaluatorsStr = "None";
            } else {
                evaluatorsStr = evaluators.stream()
                        .map(Evaluator::getFullName)  // Assumes Evaluator extends User and has getFullName()
                        .collect(Collectors.joining(", "));
            }
            writer.println("Evaluators: " + evaluatorsStr);

            writer.println("--------------------------------");
        }
        writer.println("End of Schedule Report");
    } catch (IOException e) {
        System.out.println("Error saving schedule report: " + e.getMessage());
    }
}
    // Load evaluations (lookup submission by title, evaluator by username)
    public static List<Evaluation> loadEvaluations() {
        List<Evaluation> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(EVALUATIONS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(":", -1);
                if (p.length == 7) {
                    String subTitle = p[0];
                    Submission sub = SeminarManagementSystem.submissions.stream()
                            .filter(s -> s.getResearchTitle().equals(subTitle))
                            .findFirst().orElse(null);
                    String evalUsername = p[1];
                    User u = SeminarManagementSystem.users.stream()
                            .filter(user -> user.getUsername().equals(evalUsername) && user instanceof Evaluator)
                            .findFirst().orElse(null);
                    if (sub != null && u instanceof Evaluator evaluator) {
                        Evaluation eval = new Evaluation(sub, evaluator,
                                Integer.parseInt(p[2]), Integer.parseInt(p[3]),
                                Integer.parseInt(p[4]), Integer.parseInt(p[5]), p[6]);
                        list.add(eval);
                    }
                }
            }
        } catch (IOException e) {
            // Ignore
        }
        return list;
    }

    public static void saveEvaluation(Evaluation ev, String filename) {
    try (PrintWriter writer = new PrintWriter(new FileWriter(filename, true))) {
        writer.println("=== EVALUATION REPORT ===");
        writer.println("Submission: " + ev.getSubmissionTitle());
        writer.println("Presenter: " + ev.getPresenterName());
        writer.println("Evaluator: " + ev.getEvaluatorName());
        writer.printf("Average Score: %.2f%n", ev.calculateAverage());
        writer.println("Comments: " + ev.getComments());
        writer.println("--------------------------------");
    } catch (IOException e) {
        System.out.println("Error: " + e.getMessage());
    }
}

    // Load awards (lookup winner submission by title)
    public static List<Award> loadAwards() {
        List<Award> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(AWARDS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(":", -1);
                if (p.length == 2) {
                    String category = p[0];
                    String winnerTitle = p[1];
                    Submission winner = SeminarManagementSystem.submissions.stream()
                            .filter(s -> s.getResearchTitle().equals(winnerTitle))
                            .findFirst().orElse(null);
                    if (winner != null) {
                        list.add(new Award(category, winner));
                    }
                }
            }
        } catch (IOException e) {
            // Ignore
        }
        return list;
    }

    public static void saveAwardReport(String peoplesChoice, String bestPoster, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename, true))) { // 'true' to append
            writer.println("\n=== AWARD REPORT ===");
            if (peoplesChoice != null) {
                writer.println("People's Choice Award: " + peoplesChoice);
            }
            if (bestPoster != null) {
                writer.println("Best Poster Award: " + bestPoster);
            }
            writer.println("End of Award Report");
        } catch (IOException e) {
            System.out.println("Error saving awards: " + e.getMessage());
        }
    }

        public static void saveAward(Award award) {
            try (PrintWriter out = new PrintWriter(new FileWriter("award.txt", true))) {
                out.println(award.getAwardType() + " Winner: " + award.getWinnerName());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
}