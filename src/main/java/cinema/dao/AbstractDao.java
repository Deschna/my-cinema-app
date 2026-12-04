package cinema.dao;

import cinema.exception.DataProcessingException;
import cinema.exception.ResourceReferencedException;
import java.util.List;
import java.util.Optional;
import org.hibernate.LockMode;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

/**
 * Uses the Hibernate session bound by Spring to the calling service's transaction.
 */
public abstract class AbstractDao<T> {
    protected final SessionFactory factory;
    private final Class<T> clazz;

    public AbstractDao(SessionFactory factory, Class<T> clazz) {
        this.factory = factory;
        this.clazz = clazz;
    }

    public T add(T t) {
        try {
            factory.getCurrentSession().save(t);
            return t;
        } catch (Exception e) {
            throw new DataProcessingException("Error during insert operation for "
                    + clazz.getSimpleName(), e);
        }
    }

    public Optional<T> get(Long id) {
        return findById(id, LockMode.NONE);
    }

    public Optional<T> getForUpdate(Long id) {
        return findById(id, LockMode.PESSIMISTIC_WRITE);
    }

    public List<T> getAll() {
        try {
            return factory.getCurrentSession()
                    .createQuery("from " + clazz.getSimpleName(), clazz).getResultList();
        } catch (Exception e) {
            throw new DataProcessingException("Error during list operation for "
                    + clazz.getSimpleName(), e);
        }
    }

    public void delete(T entity) {
        try {
            factory.getCurrentSession().delete(entity);
        } catch (Exception e) {
            throw new DataProcessingException("Error during delete operation for "
                    + clazz.getSimpleName(), e);
        }
    }

    public boolean deleteWithLockAndFlush(Long id) {
        String errorMessage = "Error during delete operation for "
                + clazz.getSimpleName() + ", id: " + id;
        try {
            Session session = factory.getCurrentSession();
            T entity = session.get(clazz, id, LockMode.PESSIMISTIC_WRITE);
            if (entity == null) {
                return false;
            }
            delete(entity);
            // Execute the DELETE here so this DAO can classify a foreign key violation.
            session.flush();
            return true;
        } catch (Exception e) {
            if (MySqlConstraintErrors.isReferencedRow(e)) {
                throw new ResourceReferencedException(
                        errorMessage + "; resource is still referenced", e);
            }
            if (e instanceof DataProcessingException failure) {
                throw failure;
            }
            throw new DataProcessingException(errorMessage, e);
        }
    }

    private Optional<T> findById(Long id, LockMode lockMode) {
        try {
            return Optional.ofNullable(factory.getCurrentSession().get(clazz, id, lockMode));
        } catch (Exception e) {
            throw new DataProcessingException("Error during lookup operation for "
                    + clazz.getSimpleName() + ", id: " + id, e);
        }
    }
}
