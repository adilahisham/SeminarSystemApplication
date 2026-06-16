import java.util.ArrayList;
import java.util.List;

public class Session {
    private int id;
    private String date;
    private String venue;
    private String type; 
    private List<Student> presenters = new ArrayList<>();
    private List<Evaluator> evaluators = new ArrayList<>();

    public Session(String date, String venue, String type) {
        this.date = date;
        this.venue = venue;
        this.type = type;
    }

    // This is the method the FileManager needs to call
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getDate() { return date; }
    public String getVenue() { return venue; }
    public String getType() { return type; }
    public List<Student> getPresenters() { return presenters; }
    public List<Evaluator> getEvaluators() { return evaluators; }

    public void addPresenter(Student p) { presenters.add(p); }
    public void addEvaluator(Evaluator e) { evaluators.add(e); }
}