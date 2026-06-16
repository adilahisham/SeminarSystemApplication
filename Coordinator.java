public class Coordinator extends User {

    public Coordinator(String username, String password, String fullName, String email) {
        super(username, password, fullName, email, RoleType.COORDINATOR);
    }
}