package cinema.service;

import cinema.model.MovieSession;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface MovieSessionService {
    List<MovieSession> getAll();

    List<MovieSession> findAvailableSessions(Long movieId, LocalDate date);

    MovieSession create(Long movieId, Long cinemaHallId, LocalDateTime showTime);

    MovieSession get(Long id);

    // Requires a caller transaction, which holds the lock until it ends.
    MovieSession getForUpdate(Long id);

    // Must run in the transaction that records the purchase.
    void validateTicketAvailability(Map<Long, Long> ticketQuantitiesBySession);

    MovieSession update(Long id, Long movieId, Long cinemaHallId, LocalDateTime showTime);

    void delete(Long id);
}
