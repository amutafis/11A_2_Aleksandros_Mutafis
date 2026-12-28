package bg.tues.paytues.service;

import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.repository.UserRepository;

import java.util.Optional;

public class AuthenticationService {

    private final UserRepository users;
    private final PasswordHasher passwordHasher;

    public AuthenticationService(UserRepository users, PasswordHasher passwordHasher) {
        this.users = users;
        this.passwordHasher = passwordHasher;
    }

    public User login(String email, String password) {
        User user = users.findByEmail(Emails.normalize(email))
                .filter(candidate -> passwordHasher.matches(password, candidate.passwordHash()))
                .orElseThrow(() -> new BusinessRuleException("Грешен имейл или парола."));
        user.requireNotBlocked();
        return user;
    }

    /** Влезлият потребител, освен ако междувременно не е бил блокиран. */
    public Optional<User> findActiveUser(long userId) {
        return users.findById(userId).filter(user -> !user.blocked());
    }
}
