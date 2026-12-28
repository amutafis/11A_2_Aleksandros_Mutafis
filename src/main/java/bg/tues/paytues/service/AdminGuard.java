package bg.tues.paytues.service;

import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.repository.UserRepository;

/** Пази административните операции, независимо от кой интерфейс са извикани. */
public class AdminGuard {

    private final UserRepository users;

    public AdminGuard(UserRepository users) {
        this.users = users;
    }

    public void requireAdmin(long userId) {
        users.findById(userId)
                .filter(User::isAdmin)
                .orElseThrow(() -> new BusinessRuleException("Операцията е само за администратори."));
    }
}
