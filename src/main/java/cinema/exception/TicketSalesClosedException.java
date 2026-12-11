package cinema.exception;

public class TicketSalesClosedException extends RuntimeException {
    private final long movieSessionId;

    public TicketSalesClosedException(long movieSessionId) {
        this.movieSessionId = movieSessionId;
    }

    public long getMovieSessionId() {
        return movieSessionId;
    }
}
