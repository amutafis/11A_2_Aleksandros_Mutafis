package bg.tues.paytues.support;

import bg.tues.paytues.domain.Transaction;
import bg.tues.paytues.domain.TransactionStatus;
import bg.tues.paytues.repository.TransactionRepository;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryTransactionRepository implements TransactionRepository {

    private final Map<Long, Transaction> transactions = new LinkedHashMap<>();

    @Override
    public Transaction add(Transaction transaction) {
        Transaction saved = transaction.withId(transactions.size() + 1);
        transactions.put(saved.id(), saved);
        return saved;
    }

    @Override
    public void updateDecision(Transaction transaction) {
        transactions.put(transaction.id(), transaction);
    }

    @Override
    public Optional<Transaction> lockById(long id) {
        return Optional.ofNullable(transactions.get(id));
    }

    @Override
    public List<Transaction> findByAccountId(long accountId) {
        return transactions.values().stream()
                .filter(transaction -> transaction.fromAccountId() == accountId
                        || Long.valueOf(accountId).equals(transaction.toAccountId()))
                .sorted(Comparator.comparing(Transaction::id).reversed())
                .toList();
    }

    @Override
    public List<Transaction> findPending() {
        return transactions.values().stream()
                .filter(transaction -> transaction.status() == TransactionStatus.PENDING)
                .toList();
    }
}
