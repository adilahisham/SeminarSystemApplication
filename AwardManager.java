import java.util.*;

public class AwardManager {
    private List<Evaluation> nominations;

    public AwardManager() {
        nominations = new ArrayList<>();
    }

    public Submission computeBestOral() {
        // Logic similar to before, filter Oral
        return findWinner(PresentationType.ORAL);
    }

    public Submission computeBestPoster() {
        return findWinner(PresentationType.POSTER);
    }

    public Submission computePeoplesChoice() {
        // Highest overall average
        return SeminarManagementSystem.evaluations.stream()
                .max(Comparator.comparing(Evaluation::getAverageScore))
                .map(Evaluation::getSubmission)
                .orElse(null);
    }

    private Submission findWinner(PresentationType type) {
    return SeminarManagementSystem.evaluations.stream()
            .filter(e -> e.getSubmission().getPresentationTypeEnum() == type)
            .max(Comparator.comparing(Evaluation::getAverageScore))
            .map(Evaluation::getSubmission)
            .orElse(null);
}
}