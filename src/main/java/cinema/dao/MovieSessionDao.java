package cinema.dao;

import cinema.model.MovieSession;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MovieSessionDao {
    MovieSession add(MovieSession movieSession);

    Optional<MovieSession> get(Long id);

    List<MovieSession> getAll();

    // Requires a caller transaction. Returns false when the session does not exist.
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    boolean lockById(Long id);

    int getCinemaHallCapacity(Long movieSessionId);

    long countSoldTickets(Long id);

    // Includes tickets in shopping carts as well as sold tickets.
    boolean hasAnyTickets(Long id);

    List<MovieSession> findAvailableSessions(Long movieId, LocalDate date, LocalDateTime now);

    boolean deleteWithLockAndFlush(Long id);
}
