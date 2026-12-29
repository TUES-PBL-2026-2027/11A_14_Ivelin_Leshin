package holterlog.repository;

/**
 * Storage failed: the database cannot be reached or rejected a statement. Unchecked, so the
 * services do not have to know about SQLException; the in-memory repositories never throw it.
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataAccessException(String message) {
        super(message);
    }
}
