package cinema.exception;

public class MovieSessionLockConflictException extends RuntimeException {
    public MovieSessionLockConflictException(long movieSessionId, Throwable cause) {
        super("Could not lock movie session with ID " + movieSessionId, cause);
    }
}
