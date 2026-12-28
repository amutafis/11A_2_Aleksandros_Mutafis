package bg.tues.paytues.repository;

import bg.tues.paytues.domain.Account;
import bg.tues.paytues.domain.Iban;

import java.util.Optional;

public interface AccountRepository {

    /** Записва нова сметка и я връща с попълнен id. */
    Account add(Account account);

    void updateBalance(Account account);

    Optional<Account> findByUserId(long userId);

    Optional<Account> findByIban(Iban iban);

    /**
     * Прочита сметката и я заключва до края на текущата {@link UnitOfWork},
     * за да не може друг превод да промени баланса междувременно.
     */
    Account lockById(long id);
}
