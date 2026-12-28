package bg.tues.paytues.domain;

/** Потребител: клиент или администратор. {@code id} е null, докато не бъде записан. */
public record User(Long id, String email, String passwordHash, String fullName, Role role, boolean blocked) {

    public static User newClient(String email, String passwordHash, String fullName) {
        return new User(null, email, passwordHash, fullName, Role.USER, false);
    }

    public static User newAdmin(String email, String passwordHash, String fullName) {
        return new User(null, email, passwordHash, fullName, Role.ADMIN, false);
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public User withId(long newId) {
        return new User(newId, email, passwordHash, fullName, role, blocked);
    }

    public User withBlocked(boolean newBlocked) {
        return new User(id, email, passwordHash, fullName, role, newBlocked);
    }

    public void requireNotBlocked() {
        if (blocked) {
            throw new ClientBlockedException();
        }
    }
}
