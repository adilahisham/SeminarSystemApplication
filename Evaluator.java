public class Evaluator extends User {

    public Evaluator(String username, String password, String fullName, String email) {
        super(username, password, fullName, email, RoleType.EVALUATOR);
    }
}