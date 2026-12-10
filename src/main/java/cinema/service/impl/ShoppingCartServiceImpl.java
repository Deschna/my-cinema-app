package cinema.service.impl;

import cinema.dao.ShoppingCartDao;
import cinema.dao.TicketDao;
import cinema.exception.ResourceNotFoundException;
import cinema.model.MovieSession;
import cinema.model.ShoppingCart;
import cinema.model.Ticket;
import cinema.model.User;
import cinema.service.MovieSessionService;
import cinema.service.ShoppingCartService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {
    private final ShoppingCartDao shoppingCartDao;
    private final TicketDao ticketDao;
    private final MovieSessionService movieSessionService;

    public ShoppingCartServiceImpl(ShoppingCartDao shoppingCartDao, TicketDao ticketDao,
                                   MovieSessionService movieSessionService) {
        this.shoppingCartDao = shoppingCartDao;
        this.ticketDao = ticketDao;
        this.movieSessionService = movieSessionService;
    }

    @Override
    // The cart is read first. READ_COMMITTED lets us see session edits committed
    // while we wait for the session lock.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Ticket addTicket(Long movieSessionId, User user) {
        // Lock the cart before the session to avoid deadlocks with checkout.
        final ShoppingCart shoppingCart = shoppingCartDao.getByUserForUpdate(user);
        MovieSession movieSession = movieSessionService.getForUpdate(movieSessionId);
        Ticket ticket = new Ticket();
        ticket.setMovieSession(movieSession);
        ticket.setUser(user);
        ticketDao.add(ticket);
        shoppingCart.getTickets().add(ticket);
        return ticket;
    }

    @Override
    @Transactional
    public void removeTicket(Long ticketId, User user) {
        List<Ticket> tickets = shoppingCartDao.getByUserForUpdate(user).getTickets();
        Ticket ticket = tickets.stream()
                .filter(cartTicket -> cartTicket.getId().equals(ticketId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found in cart"));
        // Hibernate removes the cart link on flush before deleting the ticket it references.
        tickets.remove(ticket);
        ticketDao.delete(ticket);
    }

    @Override
    @Transactional(readOnly = true)
    public ShoppingCart getByUser(User user) {
        return shoppingCartDao.getByUser(user);
    }

    @Override
    // The caller's transaction must hold the lock through the cart mutation and commit.
    @Transactional(propagation = Propagation.MANDATORY)
    public ShoppingCart getByUserForUpdate(User user) {
        return shoppingCartDao.getByUserForUpdate(user);
    }

    @Override
    @Transactional
    public void registerNewShoppingCart(User user) {
        ShoppingCart shoppingCart = new ShoppingCart();
        shoppingCart.setUser(user);
        shoppingCartDao.add(shoppingCart);
    }
}
