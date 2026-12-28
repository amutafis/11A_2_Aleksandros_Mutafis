package bg.tues.paytues.repository;

import bg.tues.paytues.domain.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    /** Записва нов потребител и го връща с попълнен id. */
    User add(User user);

    void update(User user);

    Optional<User> findById(long id);

    Optional<User> findByEmail(String email);

    /** Всички клиенти (без администраторите), подредени по име. */
    List<User> findClients();
}
