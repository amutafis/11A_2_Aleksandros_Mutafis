package bg.tues.paytues.persistence;

import bg.tues.paytues.domain.Account;
import bg.tues.paytues.domain.Iban;
import bg.tues.paytues.domain.Money;
import bg.tues.paytues.repository.AccountRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcAccountRepository implements AccountRepository {

    private static final String SELECT = "SELECT id, user_id, iban, balance FROM accounts ";

    private final Database database;

    public JdbcAccountRepository(Database database) {
        this.database = database;
    }

    @Override
    public Account add(Account account) {
        long id = database.insert("INSERT INTO accounts (user_id, iban, balance) VALUES (?, ?, ?) RETURNING id",
                account.userId(), account.iban().value(), account.balance().amount());
        return account.withId(id);
    }

    @Override
    public void updateBalance(Account account) {
        database.update("UPDATE accounts SET balance = ? WHERE id = ?", account.balance().amount(), account.id());
    }

    @Override
    public Optional<Account> findByUserId(long userId) {
        return database.queryOne(SELECT + "WHERE user_id = ? ORDER BY id LIMIT 1",
                JdbcAccountRepository::toAccount, userId);
    }

    @Override
    public Optional<Account> findByIban(Iban iban) {
        return database.queryOne(SELECT + "WHERE iban = ?", JdbcAccountRepository::toAccount, iban.value());
    }

    @Override
    public Account lockById(long id) {
        return database.queryOne(SELECT + "WHERE id = ? FOR UPDATE", JdbcAccountRepository::toAccount, id)
                .orElseThrow();
    }

    private static Account toAccount(ResultSet row) throws SQLException {
        return new Account(
                row.getLong("id"),
                row.getLong("user_id"),
                new Iban(row.getString("iban")),
                new Money(row.getBigDecimal("balance")));
    }
}
