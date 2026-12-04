package sdams.service;

import sdams.model.*;
import sdams.repository.DataStore;
import sdams.repository.UserRepository;
import java.util.Optional;

public final class AuthenticationService {
    private final UserRepository users;
    public AuthenticationService(DataStore store) { this.users = new UserRepository(store); }

    public Optional<User> authenticate(String username, String password) {
        return users.findActiveCredentials(username, password).map(this::makeUser);
    }

    private User makeUser(String[] r) {
        String role = r[4].toUpperCase();
        return switch (role) {
            case "MANAGER" -> new Manager(r[0], r[1], r[2], r[3], r[5], r[6], r[7]);
            case "ADMINISTRATOR" -> new Administrator(r[0], r[1], r[2], r[3], r[5], r[6], r[7]);
            case "INSTRUCTOR" -> new Instructor(r[0], r[1], r[2], r[3], r[5], r[6], r[7]);
            case "STUDENT" -> new Student(r[0], r[1], r[2], r[3], r[5], r[6], r[7]);
            case "FACILITIES_OFFICER" -> new FacilitiesOfficer(r[0], r[1], r[2], r[3], r[5], r[6], r[7]);
            case "ATTENDANCE_OFFICER" -> new AttendanceOfficer(r[0], r[1], r[2], r[3], r[5], r[6], r[7]);
            default -> throw new IllegalStateException("Unsupported account role");
        };
    }
}
