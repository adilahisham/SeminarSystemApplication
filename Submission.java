public class Submission {
    private String researchTitle;  // Renamed from title to match diagram
    private String abstractText;  // Renamed from abstractText
    private String supervisorName;  // Renamed from supervisor
    private PresentationType presentationType; // Now enum
    private String filePath;
    private Student student;
    private String uploadDate;  // Added to match diagram
    private String submissionStatus = "Pending";  // Added to match diagram

    public Submission(Student student, String researchTitle, String abstractText, String supervisorName, PresentationType presentationType) {
        this.student = student;
        this.researchTitle = researchTitle;
        this.abstractText = abstractText;
        this.supervisorName = supervisorName;
        this.presentationType = presentationType;
    }

    public void uploadMaterials(String filePath) {
        this.filePath = filePath;
    }

    public Student getStudent() { return student; }
    public String getResearchTitle() { return researchTitle; }  // Renamed getter
    
    // Fixed: Return String representation of enum
    public String getPresentationType() { 
        return presentationType.toString(); // Converts ORAL/POSTER to "ORAL"/"POSTER"
    }
    
    // Add this getter for AwardManager comparison
    public PresentationType getPresentationTypeEnum() {
        return presentationType;
    }


    public String getFilePath() { return filePath; }
    public String getAbstractText() { return abstractText; }  // Added
    public String getSupervisorName() { return supervisorName; }  // Added (renamed)
    public String getUploadDate() { return uploadDate; }  // Added
    public void setUploadDate(String uploadDate) { this.uploadDate = uploadDate; }  // Added
    public String getSubmissionStatus() { return submissionStatus; }  // Added
    public void setSubmissionStatus(String submissionStatus) { this.submissionStatus = submissionStatus; }  // Added

    // Legacy compatibility getters (to avoid changing all calls)
    public String getTitle() { return getResearchTitle(); }
    public String getSupervisor() { return getSupervisorName(); }
}