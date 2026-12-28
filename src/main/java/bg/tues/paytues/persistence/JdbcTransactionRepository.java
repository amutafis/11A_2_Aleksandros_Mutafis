package bg.tues.paytues.persistence;

import bg.tues.paytues.domain.Description;
import bg.tues.paytues.domain.Iban;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.domain.Transaction;
import bg.tues.paytues.domain.TransactionStatus;
import bg.tues.paytues.repository.TransactionRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcTransactionRepository implements TransactionRepository {

    /** IBAN на получателя идва от сметката му или, при външен превод, от external_iban. */
    private static final String SELECT = """
            SELECT t.id, t.from_account_id, sender.iban AS from_iban,
                   t.to_account_id, COALESCE(recipient.iban, t.external_iban) AS to_iban,
                   t.amount, t.description, t.status, t.created_at, t.approved_by, t.decided_at
            FROM transactions t
            JOIN accounts sender ON sender.id = t.from_account_id
            LEFT JOIN accounts recipient ON recipient.id = t.to_account_id
            """;

    private final Database database;

    public JdbcTransactionRepository(Database database) {
        this.database = database;
    }

    @Override
    public Transaction add(Transaction transaction) {
        String externalIban = transaction.isExternal() ? transaction.toIban().value() : null;
        long id = database.insert("""
                INSERT INTO transactions
                    (from_account_id, to_account_id, external_iban, amount, description, status, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id
                """, transaction.fromAccountId(), transaction.toAccountId(), externalIban,
                transaction.amount().amount(), transaction.description().text(), transaction.status().name(),
                SqlTime.toSql(transaction.createdAt()));
        return transaction.withId(id);
    }

    @Override
    public void updateDecision(Transaction transaction) {
        database.update("UPDATE transactions SET status = ?, approved_by = ?, decided_at = ? WHERE id = ?",
                transaction.status().name(), transaction.approvedBy(), SqlTime.toSql(transaction.decidedAt()),
                transaction.id());
    }

    @Override
    public Optional<Transaction> lockById(long id) {
        return database.queryOne(SELECT + "WHERE t.id = ? FOR UPDATE OF t",
                JdbcTransactionRepository::toTransaction, id);
    }

    @Override
    public List<Transaction> findByAccountId(long accountId) {
        return database.query(SELECT + """
                WHERE t.from_account_id = ? OR t.to_account_id = ?
                ORDER BY t.created_at DESC, t.id DESC
                """, JdbcTransactionRepository::toTransaction, accountId, accountId);
    }

    @Override
    public List<Transaction> findPending() {
        return database.query(SELECT + "WHERE t.status = 'PENDING' ORDER BY t.created_at, t.id",
                JdbcTransactionRepository::toTransaction);
    }

    private static Transaction toTransaction(ResultSet row) throws SQLException {
        return new Transaction(
                row.getLong("id"),
                row.getLong("from_account_id"),
                new Iban(row.getString("from_iban")),
                row.getObject("to_account_id", Long.class),
                new Iban(row.getString("to_iban")),
                new Money(row.getBigDecimal("amount")),
                new Description(row.getString("description")),
                TransactionStatus.valueOf(row.getString("status")),
                SqlTime.read(row, "created_at"),
                row.getObject("approved_by", Long.class),
                SqlTime.read(row, "decided_at"));
    }
}
