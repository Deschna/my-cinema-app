package cinema.controller;

import cinema.controller.mapper.ResponseDtoMapper;
import cinema.dto.response.OrderResponseDto;
import cinema.model.Order;
import cinema.model.User;
import cinema.service.OrderService;
import cinema.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Orders")
@RequestMapping(value = "/orders", produces = MediaType.APPLICATION_JSON_VALUE)
public class OrderController {
    private final OrderService orderService;
    private final UserService userService;
    private final ResponseDtoMapper<OrderResponseDto, Order> orderResponseDtoMapper;

    public OrderController(OrderService orderService,
                           UserService userService,
                           ResponseDtoMapper<OrderResponseDto, Order> orderResponseDtoMapper) {
        this.orderService = orderService;
        this.userService = userService;
        this.orderResponseDtoMapper = orderResponseDtoMapper;
    }

    @PostMapping("/complete")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "(USER) Place an order from my cart")
    public OrderResponseDto completeOrder(@Parameter(hidden = true) Authentication auth) {
        return orderResponseDtoMapper.mapToDto(
                orderService.completeOrder(getAuthenticatedUser(auth)));
    }

    @GetMapping
    @Operation(summary = "(USER) View my order history")
    public List<OrderResponseDto> getOrderHistory(@Parameter(hidden = true) Authentication auth) {
        return orderService.getOrdersHistory(getAuthenticatedUser(auth))
                .stream()
                .map(orderResponseDtoMapper::mapToDto)
                .toList();
    }

    private User getAuthenticatedUser(Authentication auth) {
        return userService.findByEmail(auth.getName()).orElseThrow(
                () -> new IllegalStateException("Authenticated user not found"));
    }
}
