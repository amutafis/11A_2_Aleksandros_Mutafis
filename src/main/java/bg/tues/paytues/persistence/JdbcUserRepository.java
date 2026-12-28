package bg.tues.paytues.persistence;

import bg.tues.paytues.domain.Role;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.repository.UserRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcUserRepository implements UserRepository {

    private static final String SELECT = "SELECT id, email, password_hash, full_name, role, blocked FROM users ";

    private final Database database;

    public JdbcUserRepository(Database database) {
        this.database = database;
    }

    @Override
    public User add(User user) {
        long id = database.insert("""
                INSERT INTO users (email, password_hash, full_name, role, blocked)
                VALUES (?, ?, ?, ?, ?) RETURNING id
                """, user.email(), user.passwordHash(), user.fullName(), user.role().name(), user.blocked());
        return user.withId(id);
    }

    @Override
    public void update(User user) {
        database.update("""
                UPDATE users SET email = ?, password_hash = ?, full_name = ?, role = ?, blocked = ?
                WHERE id = ?
                """, user.email(), user.passwordHash(), user.fullName(), user.role().name(), user.blocked(),
                user.id());
    }

    @Override
    public Optional<User> findById(long id) {
        return database.queryOne(SELECT + "WHERE id = ?", JdbcUserRepository::toUser, id);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return database.queryOne(SELECT + "WHERE email = ?", JdbcUserRepository::toUser, email);
    }

    @Override
    public List<User> findClients() {
        return database.query(SELECT + "WHERE role = 'USER' ORDER BY full_name, id", JdbcUserRepository::toUser);
    }

    private static User toUser(ResultSet row) throws SQLException {
        return new User(
                row.getLong("id"),
                row.getString("email"),
                row.getString("password_hash"),
                row.getString("full_name"),
                Role.valueOf(row.getString("role")),
                row.getBoolean("blocked"));
    }
}
