package sdams.view;

import sdams.model.User;
import sdams.repository.DataStore;

@SuppressWarnings("serial")
public final class StudentDashboard extends DashboardFrame {
    StudentDashboard(User user, DataStore store, Runnable logout) { super(user, store, logout); }
}
