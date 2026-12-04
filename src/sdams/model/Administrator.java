package sdams.model;

public final class Administrator extends User {
    public Administrator(String id, String username, String password, String name, String phone, String email, String status) {
        super(id, username, password, name, "ADMINISTRATOR", phone, email, status);
    }
    @Override public String getRoleName() { return "Administrator"; }
    @Override public String getDashboardTitle() { return "Administrator Dashboard"; }
}
