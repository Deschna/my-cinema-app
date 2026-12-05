package cinema.dao.impl;

import cinema.dao.AbstractDao;
import cinema.dao.MySqlLockErrors;
import cinema.dao.ShoppingCartDao;
import cinema.exception.CartLockConflictException;
import cinema.exception.DataProcessingException;
import cinema.model.ShoppingCart;
import cinema.model.User;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.stereotype.Repository;

@Repository
public class ShoppingCartDaoImpl extends AbstractDao<ShoppingCart> implements ShoppingCartDao {
    public ShoppingCartDaoImpl(SessionFactory factory) {
        super(factory, ShoppingCart.class);
    }

    @Override
    public ShoppingCart getByUserForUpdate(User user) {
        try {
            // The cart uses its user's ID as its primary key.
            return getForUpdate(user.getId()).orElseThrow(() -> new IllegalStateException(
                    "ShoppingCart not found for user id: " + user.getId()));
        } catch (DataProcessingException e) {
            if (MySqlLockErrors.isLockConflict(e)) {
                throw new CartLockConflictException(e);
            }
            throw e;
        }
    }

    @Override
    public ShoppingCart getByUser(User user) {
        try {
            Query<ShoppingCart> getByUser = factory.getCurrentSession().createQuery(
                    "SELECT DISTINCT sc FROM ShoppingCart sc "
                            + "left join fetch sc.tickets t "
                            + "left join fetch t.movieSession ms "
                            + "left join fetch ms.cinemaHall "
                            + "left join fetch ms.movie "
                            + "WHERE sc.user = :user", ShoppingCart.class);
            getByUser.setParameter("user", user);
            return getByUser.getSingleResult();
        } catch (Exception e) {
            throw new DataProcessingException(
                    "Error during lookup operation for ShoppingCart, user id: " + user.getId(), e);
        }
    }
}
