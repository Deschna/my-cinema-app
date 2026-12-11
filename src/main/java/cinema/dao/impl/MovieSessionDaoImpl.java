package cinema.dao.impl;

import cinema.dao.AbstractDao;
import cinema.dao.MovieSessionDao;
import cinema.dao.MySqlLockErrors;
import cinema.exception.DataProcessingException;
import cinema.exception.MovieSessionLockConflictException;
import cinema.model.MovieSession;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.stereotype.Repository;

@Repository
public class MovieSessionDaoImpl extends AbstractDao<MovieSession> implements MovieSessionDao {
    public MovieSessionDaoImpl(SessionFactory factory) {
        super(factory, MovieSession.class);
    }

    @Override
    public boolean lockById(Long id) {
        try {
            // Lock only the session row, even if Hibernate has already loaded the entity.
            return factory.getCurrentSession().createNativeQuery(
                            "SELECT id FROM movie_sessions WHERE id = :id FOR UPDATE")
                    .setParameter("id", id)
                    .uniqueResult() != null;
        } catch (Exception e) {
            if (MySqlLockErrors.isLockConflict(e)) {
                throw new MovieSessionLockConflictException(id, e);
            }
            throw new DataProcessingException("Error locking MovieSession, id: " + id, e);
        }
    }

    @Override
    public int getCinemaHallCapacity(Long movieSessionId) {
        try {
            return factory.getCurrentSession().createQuery(
                            "SELECT ms.cinemaHall.capacity FROM MovieSession ms WHERE ms.id = :id",
                            Integer.class)
                    .setParameter("id", movieSessionId)
                    .getSingleResult();
        } catch (Exception e) {
            throw new DataProcessingException("Error reading hall capacity for MovieSession, id: "
                    + movieSessionId, e);
        }
    }

    @Override
    public long countSoldTickets(Long id) {
        try {
            return factory.getCurrentSession().createQuery(
                            "SELECT count(t.id) FROM Order o JOIN o.tickets t "
                                    + "WHERE t.movieSession.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
        } catch (Exception e) {
            throw new DataProcessingException("Error counting sold tickets for MovieSession, id: "
                    + id, e);
        }
    }

    @Override
    public boolean hasAnyTickets(Long id) {
        try {
            return !factory.getCurrentSession().createQuery(
                            "SELECT t.id FROM Ticket t WHERE t.movieSession.id = :id", Long.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList().isEmpty();
        } catch (Exception e) {
            throw new DataProcessingException("Error checking tickets for MovieSession, id: "
                    + id, e);
        }
    }

    @Override
    public List<MovieSession> findAvailableSessions(
            Long movieId, LocalDate date, LocalDateTime now) {
        try {
            Query<MovieSession> getAvailableSessions = factory.getCurrentSession().createQuery("""
                    FROM MovieSession ms
                    WHERE ms.movie.id = :id
                    AND DATE_FORMAT(ms.showTime, '%Y-%m-%d') = :date
                    AND ms.showTime > :now
                    AND ms.cinemaHall.capacity > (
                        SELECT count(t.id) FROM Order o JOIN o.tickets t
                        WHERE t.movieSession.id = ms.id
                    )
                    ORDER BY ms.showTime, ms.id
                    """, MovieSession.class);
            getAvailableSessions.setParameter("id", movieId);
            getAvailableSessions.setParameter("date", date.toString());
            getAvailableSessions.setParameter("now", now);
            return getAvailableSessions.getResultList();
        } catch (Exception e) {
            throw new DataProcessingException("Error during search operation for MovieSession"
                    + ", movie id: " + movieId + ", show date: " + date, e);
        }
    }
}
