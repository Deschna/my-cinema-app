package cinema.service.impl;

import cinema.dao.MovieSessionDao;
import cinema.exception.InsufficientAvailableTicketsException;
import cinema.exception.MovieSessionInUseException;
import cinema.exception.ResourceNotFoundException;
import cinema.exception.TicketSalesClosedException;
import cinema.model.CinemaHall;
import cinema.model.Movie;
import cinema.model.MovieSession;
import cinema.service.CinemaHallService;
import cinema.service.MovieService;
import cinema.service.MovieSessionService;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MovieSessionServiceImpl implements MovieSessionService {
    private final MovieSessionDao movieSessionDao;
    private final MovieService movieService;
    private final CinemaHallService cinemaHallService;
    private final Clock clock;

    public MovieSessionServiceImpl(MovieSessionDao movieSessionDao,
                                   MovieService movieService,
                                   CinemaHallService cinemaHallService,
                                   Clock clock) {
        this.movieSessionDao = movieSessionDao;
        this.movieService = movieService;
        this.cinemaHallService = cinemaHallService;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieSession> getAll() {
        return movieSessionDao.getAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieSession> findAvailableSessions(Long movieId, LocalDate date) {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate showDate = date == null ? now.toLocalDate() : date;
        return movieSessionDao.findAvailableSessions(movieId, showDate, now);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void validateTicketAvailability(Map<Long, Long> ticketQuantitiesBySession) {
        // Lock sessions in the same order even when carts list them differently.
        List<Long> sessionIds = ticketQuantitiesBySession.keySet().stream().sorted().toList();
        for (Long sessionId : sessionIds) {
            if (!movieSessionDao.lockById(sessionId)) {
                throw new IllegalStateException("Cart ticket references missing session: "
                        + sessionId);
            }
            long remaining = movieSessionDao.getCinemaHallCapacity(sessionId)
                    - movieSessionDao.countSoldTickets(sessionId);
            if (ticketQuantitiesBySession.get(sessionId) > remaining) {
                throw new InsufficientAvailableTicketsException(sessionId);
            }
        }
        // A session can start while checkout waits for another session lock.
        LocalDateTime now = LocalDateTime.now(clock);
        for (Long sessionId : sessionIds) {
            checkSalesOpen(get(sessionId), now);
        }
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
                () -> new ResourceNotFoundException("Movie session not found by ID: " + id));
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public MovieSession getForSale(Long id) {
        lockSession(id);
        MovieSession session = get(id);
        checkSalesOpen(session, LocalDateTime.now(clock));
        return session;
    }

    @Override
    @Transactional
    public MovieSession update(Long id, Long movieId, Long cinemaHallId, LocalDateTime showTime) {
        // Hold the session lock so no tickets can be added during the update.
        lockSession(id);
        if (movieSessionDao.hasAnyTickets(id)) {
            throw new MovieSessionInUseException();
        }
        Movie movie = movieService.get(movieId);
        CinemaHall cinemaHall = cinemaHallService.get(cinemaHallId);
        MovieSession session = get(id);
        session.setMovie(movie);
        session.setCinemaHall(cinemaHall);
        session.setShowTime(showTime);
        return session;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!movieSessionDao.deleteWithLockAndFlush(id)) {
            throw new ResourceNotFoundException("Movie session not found by ID: " + id);
        }
    }

    private void lockSession(Long id) {
        if (!movieSessionDao.lockById(id)) {
            throw new ResourceNotFoundException("Movie session not found by ID: " + id);
        }
    }

    private void checkSalesOpen(MovieSession session, LocalDateTime now) {
        if (!session.getShowTime().isAfter(now)) {
            throw new TicketSalesClosedException(session.getId());
        }
    }
}
