package exception;

import java.sql.SQLException;

/**
 * Unchecked wrapper for JDBC SQLException so DAO errors propagate cleanly.
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, SQLException cause) {
        super(message, cause);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
