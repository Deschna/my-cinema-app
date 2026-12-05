package cinema.exception;

public class InsufficientAvailableTicketsException extends RuntimeException {
    private final long movieSessionId;

    public InsufficientAvailableTicketsException(long movieSessionId) {
        this.movieSessionId = movieSessionId;
    }

    public long getMovieSessionId() {
        return movieSessionId;
    }
}
