package sdams.model;

public final class FacilitiesOfficer extends User {
    public FacilitiesOfficer(String id, String username, String password, String name, String phone, String email, String status) {
        super(id, username, password, name, "FACILITIES_OFFICER", phone, email, status);
    }
    @Override public String getRoleName() { return "Facilities Officer"; }
    @Override public String getDashboardTitle() { return "Facilities Officer Dashboard"; }
}
