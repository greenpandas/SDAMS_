package sdams.model;

public final class Instructor extends User {
    public Instructor(String id, String username, String password, String name, String phone, String email, String status) {
        super(id, username, password, name, "INSTRUCTOR", phone, email, status);
    }
    @Override public String getRoleName() { return "Instructor"; }
    @Override public String getDashboardTitle() { return "Instructor Dashboard"; }
}
