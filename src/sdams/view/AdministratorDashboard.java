package sdams.view;

import sdams.model.User;
import sdams.repository.DataStore;

@SuppressWarnings("serial")
public final class AdministratorDashboard extends DashboardFrame {
    AdministratorDashboard(User user, DataStore store, Runnable logout) { super(user, store, logout); }
}
