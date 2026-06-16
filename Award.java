public class Award {
    private String category; // Best Oral, Best Poster, Peoples Choice
    private Submission winner;
    private String type;
    //private String winner;

    public Award(String category, Submission winner) {
        this.category = category;
        this.winner = winner;
        
    }
    public String getAwardType() { return type; }

   public String getWinnerName() { 
    return winner.getStudent().getFullName();
}

    public String getCategory() { return category; }
    public Submission getWinner() { return winner; }
}