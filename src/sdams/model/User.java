package sdams.model;

public abstract class User {
    private final String id;
    private final String username;
    private final String password;
    private final String fullName;
    private final String role;
    private final String phone;
    private final String email;
    private final String status;

    protected User(String id, String username, String password, String fullName,
                   String role, String phone, String email, String status) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.phone = phone;
        this.email = email;
        this.status = status;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getStatus() { return status; }
    public abstract String getRoleName();
    public abstract String getDashboardTitle();
}
