package cinema.controller.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cinema.controller.ShoppingCartController;
import cinema.controller.mapper.ResponseDtoMapper;
import cinema.controller.mapper.TicketMapper;
import cinema.dto.response.ShoppingCartResponseDto;
import cinema.model.CinemaHall;
import cinema.model.Movie;
import cinema.model.MovieSession;
import cinema.model.ShoppingCart;
import cinema.model.Ticket;
import cinema.model.User;
import cinema.service.MovieSessionService;
import cinema.service.ShoppingCartService;
import cinema.service.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

class ShoppingCartControllerParameterValidationTest {
    private static final RequestParameterValidationFixture VALIDATION =
            new RequestParameterValidationFixture();

    @Test
    void validatesMovieSessionIdBeforeCallingServices() throws Exception {
        CountingShoppingCartService shoppingCartService = new CountingShoppingCartService();
        CountingUserService userService = new CountingUserService();
        CountingMovieSessionService movieSessionService = new CountingMovieSessionService();
        try (AnnotationConfigApplicationContext context = VALIDATION.controllerContext(
                ShoppingCartController.class,
                () -> shoppingCartController(
                        shoppingCartService,
                        userService,
                        movieSessionService
                )
        )) {
            MockMvc mockMvc = VALIDATION.mockMvc(
                    context.getBean(ShoppingCartController.class)
            );
            Authentication authentication = authentication();

            mockMvc.perform(post("/shopping-carts/movie-sessions")
                            .principal(authentication)
                            .param("movieSessionId", "0"))
                    .andExpect(status().isBadRequest());
            assertEquals(0, userService.findCallCount());
            assertEquals(0, movieSessionService.getCallCount());
            assertEquals(0, shoppingCartService.addCallCount());

            MvcResult result = mockMvc.perform(post("/shopping-carts/movie-sessions")
                            .principal(authentication)
                            .param("movieSessionId", "1"))
                    .andExpect(status().isCreated())
                    .andReturn();
            JsonNode ticket = new ObjectMapper()
                    .readTree(result.getResponse().getContentAsString());
            assertEquals(42L, ticket.get("ticketId").longValue());
            assertEquals(1L, ticket.get("movieSessionId").longValue());
            assertEquals(2L, ticket.get("movieId").longValue());
            assertEquals("Test movie", ticket.get("movieTitle").textValue());
            assertEquals(3L, ticket.get("cinemaHallId").longValue());
            assertEquals("2027-01-02T18:30:45", ticket.get("showTime").textValue());
            assertEquals(1, userService.findCallCount());
            assertEquals(1, movieSessionService.getCallCount());
            assertEquals(1, shoppingCartService.addCallCount());
        }
    }

    @AfterAll
    static void closeValidatorFactory() {
        VALIDATION.close();
    }

    private static ShoppingCartController shoppingCartController(
            CountingShoppingCartService shoppingCartService,
            CountingUserService userService,
            CountingMovieSessionService movieSessionService) {
        ResponseDtoMapper<ShoppingCartResponseDto, ShoppingCart> mapper =
                shoppingCart -> new ShoppingCartResponseDto();
        return new ShoppingCartController(
                shoppingCartService,
                userService,
                movieSessionService,
                mapper,
                new TicketMapper()
        );
    }

    private static Authentication authentication() {
        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername("user@example.com")
                .password("password")
                .authorities("ROLE_USER")
                .build();
        return new UsernamePasswordAuthenticationToken(
                principal,
                principal.getPassword(),
                principal.getAuthorities()
        );
    }

    private static final class CountingMovieSessionService implements MovieSessionService {
        private int getCalls;

        @Override
        public void validateTicketAvailability(Map<Long, Long> ticketQuantitiesBySession) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<MovieSession> findAvailableSessions(Long movieId, LocalDate date) {
            throw new UnsupportedOperationException();
        }

        @Override
        public MovieSession create(Long movieId, Long cinemaHallId, LocalDateTime showTime) {
            throw new UnsupportedOperationException();
        }

        @Override
        public MovieSession get(Long id) {
            getCalls++;
            Movie movie = new Movie();
            movie.setId(2L);
            movie.setTitle("Test movie");
            CinemaHall cinemaHall = new CinemaHall();
            cinemaHall.setId(3L);
            MovieSession session = new MovieSession();
            session.setId(id);
            session.setMovie(movie);
            session.setCinemaHall(cinemaHall);
            session.setShowTime(LocalDateTime.of(2027, 1, 2, 18, 30, 45));
            return session;
        }

        @Override
        public MovieSession update(
                Long id, Long movieId, Long cinemaHallId, LocalDateTime showTime) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void delete(Long id) {
            throw new UnsupportedOperationException();
        }

        int getCallCount() {
            return getCalls;
        }
    }

    private static final class CountingShoppingCartService implements ShoppingCartService {
        private int addCalls;

        @Override
        public Ticket addTicket(MovieSession movieSession, User user) {
            addCalls++;
            Ticket ticket = new Ticket();
            ticket.setId(42L);
            ticket.setMovieSession(movieSession);
            return ticket;
        }

        @Override
        public void removeTicket(Long ticketId, User user) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ShoppingCart getByUser(User user) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ShoppingCart getByUserForUpdate(User user) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void registerNewShoppingCart(User user) {
            throw new UnsupportedOperationException();
        }

        int addCallCount() {
            return addCalls;
        }
    }

    private static final class CountingUserService implements UserService {
        private int findCalls;

        @Override
        public User add(User user) {
            throw new UnsupportedOperationException();
        }

        @Override
        public User get(Long id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<User> findByEmail(String email) {
            findCalls++;
            User user = new User();
            user.setEmail(email);
            return Optional.of(user);
        }

        int findCallCount() {
            return findCalls;
        }
    }
}
