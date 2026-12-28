package bg.tues.paytues.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Превръща текущия ред от резултата в обект. */
@FunctionalInterface
interface RowMapper<T> {

    T map(ResultSet row) throws SQLException;
}
