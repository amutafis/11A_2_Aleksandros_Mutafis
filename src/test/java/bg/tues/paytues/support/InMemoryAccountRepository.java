package bg.tues.paytues.support;

import bg.tues.paytues.domain.Account;
import bg.tues.paytues.domain.Iban;
import bg.tues.paytues.repository.AccountRepository;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryAccountRepository implements AccountRepository {

    private final Map<Long, Account> accounts = new LinkedHashMap<>();

    @Override
    public Account add(Account account) {
        Account saved = account.withId(accounts.size() + 1);
        accounts.put(saved.id(), saved);
        return saved;
    }

    @Override
    public void updateBalance(Account account) {
        accounts.put(account.id(), account);
    }

    @Override
    public Optional<Account> findByUserId(long userId) {
        return accounts.values().stream().filter(account -> account.userId() == userId).findFirst();
    }

    @Override
    public Optional<Account> findByIban(Iban iban) {
        return accounts.values().stream().filter(account -> account.iban().equals(iban)).findFirst();
    }

    @Override
    public Account lockById(long id) {
        return Optional.ofNullable(accounts.get(id)).orElseThrow();
    }
}
