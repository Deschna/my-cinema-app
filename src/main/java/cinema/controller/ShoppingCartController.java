package cinema.controller;

import cinema.controller.mapper.ResponseDtoMapper;
import cinema.dto.request.TicketRequestDto;
import cinema.dto.response.ShoppingCartResponseDto;
import cinema.dto.response.TicketResponseDto;
import cinema.model.ShoppingCart;
import cinema.model.Ticket;
import cinema.model.User;
import cinema.service.ShoppingCartService;
import cinema.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import javax.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Shopping cart")
@RequestMapping(value = "/shopping-carts", produces = MediaType.APPLICATION_JSON_VALUE)
@Validated
public class ShoppingCartController {
    private final ShoppingCartService shoppingCartService;
    private final UserService userService;
    private final ResponseDtoMapper<ShoppingCartResponseDto, ShoppingCart>
            shoppingCartResponseDtoMapper;
    private final ResponseDtoMapper<TicketResponseDto, Ticket> ticketResponseDtoMapper;

    public ShoppingCartController(ShoppingCartService shoppingCartService,
                                  UserService userService,
                                  ResponseDtoMapper<ShoppingCartResponseDto, ShoppingCart>
                                          shoppingCartResponseDtoMapper,
                                  ResponseDtoMapper<TicketResponseDto, Ticket>
                                          ticketResponseDtoMapper) {
        this.shoppingCartService = shoppingCartService;
        this.userService = userService;
        this.shoppingCartResponseDtoMapper = shoppingCartResponseDtoMapper;
        this.ticketResponseDtoMapper = ticketResponseDtoMapper;
    }

    @PostMapping("/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "(USER) Add a ticket to my cart",
            description = "Each successful request creates a separate ticket.")
    public TicketResponseDto addToCart(
            @Parameter(hidden = true) Authentication auth,
            @RequestBody @Valid TicketRequestDto requestDto) {
        User user = getAuthenticatedUser(auth);
        Ticket ticket = shoppingCartService.addTicket(requestDto.getMovieSessionId(), user);
        return ticketResponseDtoMapper.mapToDto(ticket);
    }

    @DeleteMapping("/tickets/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "(USER) Remove a ticket from my cart")
    public void removeTicket(
            @Parameter(hidden = true) Authentication auth,
            @PathVariable @Positive
            @Parameter(example = "1", schema = @Schema(minimum = "1")) Long id) {
        shoppingCartService.removeTicket(id, getAuthenticatedUser(auth));
    }

    @GetMapping("/by-user")
    @Operation(summary = "(USER) View my cart")
    public ShoppingCartResponseDto getCart(@Parameter(hidden = true) Authentication auth) {
        return shoppingCartResponseDtoMapper.mapToDto(
                shoppingCartService.getByUser(getAuthenticatedUser(auth)));
    }

    private User getAuthenticatedUser(Authentication auth) {
        return userService.findByEmail(auth.getName()).orElseThrow(
                () -> new IllegalStateException("Authenticated user not found"));
    }
}
