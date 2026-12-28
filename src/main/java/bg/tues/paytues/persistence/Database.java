package bg.tues.paytues.persistence;

import bg.tues.paytues.repository.UnitOfWork;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Изпълнява SQL заявки и управлява транзакциите в базата.
 * Докато тече {@link #execute}, всички заявки в същата нишка използват една и съща връзка.
 */
public class Database implements UnitOfWork {

    private final DataSource dataSource;
    private final ThreadLocal<Connection> currentConnection = new ThreadLocal<>();

    public Database(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public <T> T execute(Supplier<T> work) {
        if (currentConnection.get() != null) {
            return work.get();
        }
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            currentConnection.set(connection);
            return commitOrRollback(connection, work);
        } catch (SQLException e) {
            throw new DatabaseException(e);
        } finally {
            currentConnection.remove();
        }
    }

    <T> List<T> query(String sql, RowMapper<T> mapper, Object... parameters) {
        return withStatement(sql, parameters, statement -> {
            try (ResultSet rows = statement.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rows.next()) {
                    result.add(mapper.map(rows));
                }
                return result;
            }
        });
    }

    <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... parameters) {
        return query(sql, mapper, parameters).stream().findFirst();
    }

    /** Изпълнява INSERT ... RETURNING id и връща новия ключ. */
    long insert(String sql, Object... parameters) {
        return queryOne(sql, row -> row.getLong("id"), parameters).orElseThrow();
    }

    void update(String sql, Object... parameters) {
        withStatement(sql, parameters, PreparedStatement::executeUpdate);
    }

    private static <T> T commitOrRollback(Connection connection, Supplier<T> work) throws SQLException {
        try {
            T result = work.get();
            connection.commit();
            return result;
        } catch (RuntimeException | Error e) {
            connection.rollback();
            throw e;
        }
    }

    private <T> T withStatement(String sql, Object[] parameters, StatementAction<T> action) {
        Connection shared = currentConnection.get();
        try {
            if (shared != null) {
                return runStatement(shared, sql, parameters, action);
            }
            try (Connection connection = dataSource.getConnection()) {
                return runStatement(connection, sql, parameters, action);
            }
        } catch (SQLException e) {
            throw new DatabaseException(e);
        }
    }

    private static <T> T runStatement(Connection connection, String sql, Object[] parameters,
                                      StatementAction<T> action) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            return action.run(statement);
        }
    }

    @FunctionalInterface
    private interface StatementAction<T> {
        T run(PreparedStatement statement) throws SQLException;
    }
}
