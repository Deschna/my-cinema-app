package cinema.service;

import cinema.model.MovieSession;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface MovieSessionService {
    List<MovieSession> getAll();

    // Uses today's date when date is null.
    List<MovieSession> findAvailableSessions(Long movieId, LocalDate date);

    MovieSession create(Long movieId, Long cinemaHallId, LocalDateTime showTime);

    MovieSession get(Long id);

    // Locks the session in the caller's transaction and checks whether sales are open.
    MovieSession getForSale(Long id);

    // Must run in the transaction that records the purchase.
    void validateTicketAvailability(Map<Long, Long> ticketQuantitiesBySession);

    MovieSession update(Long id, Long movieId, Long cinemaHallId, LocalDateTime showTime);

    void delete(Long id);
}
