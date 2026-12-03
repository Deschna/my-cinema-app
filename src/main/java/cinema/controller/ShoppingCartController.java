package cinema.controller;

import cinema.dto.response.ShoppingCartResponseDto;
import cinema.dto.response.TicketResponseDto;
import cinema.model.MovieSession;
import cinema.model.ShoppingCart;
import cinema.model.Ticket;
import cinema.model.User;
import cinema.service.MovieSessionService;
import cinema.service.ShoppingCartService;
import cinema.service.UserService;
import cinema.service.mapper.ResponseDtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Shopping cart")
@RequestMapping(value = "/shopping-carts", produces = MediaType.APPLICATION_JSON_VALUE)
@Validated
public class ShoppingCartController {
    private final ShoppingCartService shoppingCartService;
    private final MovieSessionService movieSessionService;
    private final UserService userService;
    private final ResponseDtoMapper<ShoppingCartResponseDto, ShoppingCart>
            shoppingCartResponseDtoMapper;
    private final ResponseDtoMapper<TicketResponseDto, Ticket> ticketResponseDtoMapper;

    public ShoppingCartController(ShoppingCartService shoppingCartService,
                                  UserService userService,
                                  MovieSessionService movieSessionService,
                                  ResponseDtoMapper<ShoppingCartResponseDto, ShoppingCart>
                                          shoppingCartResponseDtoMapper,
                                  ResponseDtoMapper<TicketResponseDto, Ticket>
                                          ticketResponseDtoMapper) {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
        this.movieSessionService = movieSessionService;
        this.shoppingCartResponseDtoMapper = shoppingCartResponseDtoMapper;
        this.ticketResponseDtoMapper = ticketResponseDtoMapper;
    }

    @PostMapping("/movie-sessions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a ticket to my cart (USER)",
            description = "Each successful request creates a separate ticket.")
    public TicketResponseDto addToCart(
            @Parameter(hidden = true) Authentication auth,
            @RequestParam @Positive
            @Parameter(description = "Movie session ID from "
                    + "GET /movie-sessions/available", example = "1")
            Long movieSessionId) {
        UserDetails details = (UserDetails) auth.getPrincipal();
        String email = details.getUsername();
        User user = userService.findByEmail(email).orElseThrow(
                () -> new RuntimeException("User with email " + email + " not found"));
        MovieSession movieSession = movieSessionService.get(movieSessionId);
        return ticketResponseDtoMapper.mapToDto(shoppingCartService.addTicket(movieSession, user));
    }

    @GetMapping("/by-user")
    @Operation(summary = "View my cart (USER)")
    public ShoppingCartResponseDto getByUser(@Parameter(hidden = true) Authentication auth) {
        UserDetails details = (UserDetails) auth.getPrincipal();
        String email = details.getUsername();
        User user = userService.findByEmail(email).orElseThrow(
                () -> new RuntimeException("User with email " + email + " not found"));
        return shoppingCartResponseDtoMapper.mapToDto(shoppingCartService.getByUser(user));
    }
}
