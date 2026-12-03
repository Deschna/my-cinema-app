package cinema.dao;

import cinema.model.ShoppingCart;
import cinema.model.User;

public interface ShoppingCartDao {
    ShoppingCart add(ShoppingCart shoppingCart);

    ShoppingCart getByUser(User user);

    // Access lazy associations within the same transaction.
    ShoppingCart getByUserForUpdate(User user);
}
