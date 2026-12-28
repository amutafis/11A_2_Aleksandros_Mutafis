package bg.tues.paytues.repository;

import bg.tues.paytues.domain.Transaction;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository {

    /** Записва нов превод и го връща с попълнен id. */
    Transaction add(Transaction transaction);

    /** Записва решението на администратора (статус, кой и кога). */
    void updateDecision(Transaction transaction);

    /** Прочита превода и го заключва до края на текущата {@link UnitOfWork}. */
    Optional<Transaction> lockById(long id);

    /** Изходящите и входящите преводи на сметката, най-новите първи. */
    List<Transaction> findByAccountId(long accountId);

    /** Преводите, които чакат решение, най-старите първи. */
    List<Transaction> findPending();
}
