public class Evaluation {
    // 1. These fields MUST be defined here
    private Submission submission;
    private Evaluator evaluator;
    private int problemClarityScore;
    private int methodologyScore;
    private int resultsScore;
    private int presentationScore;
    private String comments;

    public Evaluation(Submission submission, Evaluator evaluator, 
                      int problemClarity, int methodology, 
                      int results, int presentation, String comments) {
        this.submission = submission;
        this.evaluator = evaluator;
        this.problemClarityScore = problemClarity;
        this.methodologyScore = methodology;
        this.resultsScore = results;
        this.presentationScore = presentationScore; // Fix typo: this should be presentation;
        this.comments = comments;
    }

    // Getters for the ReportGenerator
    public Submission getSubmission() { return submission; }
    public String getSubmissionTitle() { return submission.getTitle(); }
    public int getClarityScore() { return problemClarityScore; }
    public int getMethodologyScore() { return methodologyScore; }
    public int getResultScore() { return resultsScore; }
    public int getPresentationScore() { return presentationScore; }
    public String getComments() { return comments; }

    public double calculateAverage() {
        return (problemClarityScore + methodologyScore + resultsScore + presentationScore) / 4.0;
    }
    // Change the name to match AwardManager's expectations
    public double getAverageScore() {
        return (problemClarityScore + methodologyScore + resultsScore + presentationScore) / 4.0;
    }

    // Ensure these call the correct methods in your other classes
    public String getPresenterName() { 
    // Call getName() on the Student object returned by getStudent()
    return submission.getStudent().getFullName(); 
}

    public String getEvaluatorName() { 
        return evaluator.getUsername(); // Check if your Evaluator class uses getUsername() or getName()
    }
}