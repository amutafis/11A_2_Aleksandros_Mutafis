package bg.tues.paytues.support;

import bg.tues.paytues.domain.User;
import bg.tues.paytues.repository.UserRepository;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserRepository implements UserRepository {

    private final Map<Long, User> users = new LinkedHashMap<>();

    @Override
    public User add(User user) {
        User saved = user.withId(users.size() + 1);
        users.put(saved.id(), saved);
        return saved;
    }

    @Override
    public void update(User user) {
        users.put(user.id(), user);
    }

    @Override
    public Optional<User> findById(long id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return users.values().stream().filter(user -> user.email().equals(email)).findFirst();
    }

    @Override
    public List<User> findClients() {
        return users.values().stream()
                .filter(user -> !user.isAdmin())
                .sorted(Comparator.comparing(User::fullName))
                .toList();
    }
}
