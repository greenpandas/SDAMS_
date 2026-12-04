package sdams.model;

public final class Student extends User {
    public Student(String id, String username, String password, String name, String phone, String email, String status) {
        super(id, username, password, name, "STUDENT", phone, email, status);
    }
    @Override public String getRoleName() { return "Student"; }
    @Override public String getDashboardTitle() { return "Student Dashboard"; }
}
