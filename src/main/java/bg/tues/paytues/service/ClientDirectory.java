package bg.tues.paytues.service;

import bg.tues.paytues.domain.Account;
import bg.tues.paytues.domain.BusinessRuleException;
import bg.tues.paytues.domain.User;
import bg.tues.paytues.repository.AccountRepository;
import bg.tues.paytues.repository.UserRepository;

/** Намира клиенти и техните сметки; общо за всички услуги, които работят от името на клиент. */
public class ClientDirectory {

    private final UserRepository users;
    private final AccountRepository accounts;

    public ClientDirectory(UserRepository users, AccountRepository accounts) {
        this.users = users;
        this.accounts = accounts;
    }

    public User requireClient(long userId) {
        return users.findById(userId)
                .filter(user -> !user.isAdmin())
                .orElseThrow(() -> new BusinessRuleException("Няма такъв клиент."));
    }

    /** Клиент, който има право да извършва операции (не е блокиран). */
    public User requireActive(long userId) {
        User client = requireClient(userId);
        client.requireNotBlocked();
        return client;
    }

    public User requireByEmail(String email) {
        return users.findByEmail(Emails.normalize(email))
                .filter(user -> !user.isAdmin())
                .orElseThrow(() -> new BusinessRuleException("Няма клиент с този имейл."));
    }

    public Account accountOf(long userId) {
        return accounts.findByUserId(userId)
                .orElseThrow(() -> new BusinessRuleException("Клиентът няма сметка."));
    }
}
