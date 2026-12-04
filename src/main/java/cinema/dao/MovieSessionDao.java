package cinema.dao;

import cinema.model.MovieSession;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MovieSessionDao {
    MovieSession add(MovieSession movieSession);

    Optional<MovieSession> get(Long id);

    Optional<MovieSession> getForUpdate(Long id);

    List<MovieSession> findAvailableSessions(Long movieId, LocalDate date);

    boolean deleteWithLockAndFlush(Long id);
}
