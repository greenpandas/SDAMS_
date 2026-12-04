package sdams.repository;

import java.util.Optional;

public final class UserRepository {
    private final DataStore store;

    public UserRepository(DataStore store) { this.store = store; }

    public Optional<String[]> findActiveCredentials(String username, String password) {
        return store.rows("users").stream()
                .filter(row -> row[1].equals(username) && row[2].equals(password)
                        && row[7].equalsIgnoreCase("ACTIVE"))
                .findFirst().map(String[]::clone);
    }
}
