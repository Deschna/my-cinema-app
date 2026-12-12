package cinema.service.impl;

import cinema.dao.OrderDao;
import cinema.exception.EmptyCartException;
import cinema.model.Order;
import cinema.model.ShoppingCart;
import cinema.model.User;
import cinema.service.MovieSessionService;
import cinema.service.OrderService;
import cinema.service.ShoppingCartService;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl implements OrderService {
    private final OrderDao orderDao;
    private final ShoppingCartService shoppingCartService;
    private final MovieSessionService movieSessionService;
    private final Clock clock;

    public OrderServiceImpl(OrderDao orderDao, ShoppingCartService shoppingCartService,
                            MovieSessionService movieSessionService, Clock clock) {
        this.orderDao = orderDao;
        this.shoppingCartService = shoppingCartService;
        this.movieSessionService = movieSessionService;
        this.clock = clock;
    }

    @Override
    // Capacity reads must see purchases committed while this checkout waited for a session.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Order completeOrder(User user) {
        // Lock the cart before its sessions to avoid deadlocks with add-to-cart requests.
        ShoppingCart shoppingCart = shoppingCartService.getByUserForUpdate(user);
        if (shoppingCart.getTickets().isEmpty()) {
            throw new EmptyCartException();
        }
        Map<Long, Long> ticketQuantitiesBySession = shoppingCart.getTickets().stream()
                .collect(Collectors.groupingBy(ticket -> ticket.getMovieSession().getId(),
                        Collectors.counting()));
        movieSessionService.validateTicketAvailability(ticketQuantitiesBySession);
        Order order = new Order();
        order.setOrderTime(LocalDateTime.now(clock));
        // Reusing the cart's Hibernate collection can remove its ticket links on flush.
        order.setTickets(new ArrayList<>(shoppingCart.getTickets()));
        order.setUser(shoppingCart.getUser());
        orderDao.add(order);
        // Hibernate removes the links when it flushes this managed collection.
        shoppingCart.getTickets().clear();
        return order;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersHistory(User user) {
        return orderDao.getOrdersHistory(user);
    }
}
