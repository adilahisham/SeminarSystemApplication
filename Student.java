public class Student extends User {
    public Student(String username, String password, String fullName, String email) {
        super(username, password, fullName, email, RoleType.STUDENT);
    }
}
