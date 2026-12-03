package cinema.service;

import cinema.model.MovieSession;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface MovieSessionService {
    List<MovieSession> findAvailableSessions(Long movieId, LocalDate date);

    MovieSession create(Long movieId, Long cinemaHallId, LocalDateTime showTime);

    MovieSession get(Long id);

    MovieSession update(Long id, Long movieId, Long cinemaHallId, LocalDateTime showTime);

    void delete(Long id);
}
