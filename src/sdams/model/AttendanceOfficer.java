package sdams.model;

public final class AttendanceOfficer extends User {
    public AttendanceOfficer(String id, String username, String password, String name, String phone, String email, String status) {
        super(id, username, password, name, "ATTENDANCE_OFFICER", phone, email, status);
    }
    @Override public String getRoleName() { return "Attendance Officer"; }
    @Override public String getDashboardTitle() { return "Attendance Officer Dashboard"; }
}
