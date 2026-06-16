public abstract class User {
    private String username;
    private String password; // In real app, hash this! Never store plain text in production.
    private String fullName;
    private String email;
    private RoleType role;

    public User(String username, String password, String fullName, String email, RoleType role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    /**
     * Verifies if the entered password matches the stored one.
     * @param enteredPass the password entered by the user
     * @return true if passwords match, false otherwise
     */
    public boolean login(String enteredPass) {
        return password.equals(enteredPass);
    }

    public void logout() {
        System.out.println(fullName + " logged out.");
        // In GUI, we'll handle returning to login screen – no need for extra logic here
    }

    // Getters
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public RoleType getRole() { return role; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }  // Only used for saving/loading – insecure in production
}