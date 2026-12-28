package bg.tues.paytues.persistence;

import java.sql.SQLException;

/** Технически проблем с базата (а не нарушено бизнес правило). */
public class DatabaseException extends RuntimeException {

    DatabaseException(SQLException cause) {
        super("Грешка при работа с базата данни", cause);
    }
}
