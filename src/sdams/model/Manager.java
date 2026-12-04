package sdams.model;

public final class Manager extends User {
    public Manager(String id, String username, String password, String name, String phone, String email, String status) {
        super(id, username, password, name, "MANAGER", phone, email, status);
    }
    @Override public String getRoleName() { return "Manager"; }
    @Override public String getDashboardTitle() { return "Manager Dashboard"; }
}
