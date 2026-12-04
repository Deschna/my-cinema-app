package cinema.service.impl;

import cinema.dao.MovieSessionDao;
import cinema.exception.ResourceNotFoundException;
import cinema.model.CinemaHall;
import cinema.model.Movie;
import cinema.model.MovieSession;
import cinema.service.CinemaHallService;
import cinema.service.MovieService;
import cinema.service.MovieSessionService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovieSessionServiceImpl implements MovieSessionService {
    private final MovieSessionDao movieSessionDao;
    private final MovieService movieService;
    private final CinemaHallService cinemaHallService;

    public MovieSessionServiceImpl(MovieSessionDao movieSessionDao,
                                   MovieService movieService,
                                   CinemaHallService cinemaHallService) {
        this.movieSessionDao = movieSessionDao;
        this.movieService = movieService;
        this.cinemaHallService = cinemaHallService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieSession> findAvailableSessions(Long movieId, LocalDate date) {
        return movieSessionDao.findAvailableSessions(movieId, date);
    }

    @Override
    @Transactional
    public MovieSession create(Long movieId, Long cinemaHallId, LocalDateTime showTime) {
        MovieSession session = new MovieSession();
        session.setMovie(movieService.get(movieId));
        session.setCinemaHall(cinemaHallService.get(cinemaHallId));
        session.setShowTime(showTime);
        return movieSessionDao.add(session);
    }

    @Override
    @Transactional(readOnly = true)
    public MovieSession get(Long id) {
        return movieSessionDao.get(id).orElseThrow(
                () -> new ResourceNotFoundException("MovieSession not found by id: " + id));
    }

    @Override
    @Transactional
    public MovieSession update(Long id, Long movieId, Long cinemaHallId, LocalDateTime showTime) {
        Movie movie = movieService.get(movieId);
        CinemaHall cinemaHall = cinemaHallService.get(cinemaHallId);
        MovieSession session = movieSessionDao.getForUpdate(id).orElseThrow(
                () -> new ResourceNotFoundException("MovieSession not found by id: " + id));
        session.setMovie(movie);
        session.setCinemaHall(cinemaHall);
        session.setShowTime(showTime);
        return session;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!movieSessionDao.deleteWithLockAndFlush(id)) {
            throw new ResourceNotFoundException("MovieSession not found by id: " + id);
        }
    }
}
