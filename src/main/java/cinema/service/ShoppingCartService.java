package cinema.service;

import cinema.model.MovieSession;
import cinema.model.ShoppingCart;
import cinema.model.Ticket;
import cinema.model.User;

public interface ShoppingCartService {
    Ticket addTicket(MovieSession movieSession, User user);

    ShoppingCart getByUser(User user);

    ShoppingCart getByUserForUpdate(User user);

    void registerNewShoppingCart(User user);
}
