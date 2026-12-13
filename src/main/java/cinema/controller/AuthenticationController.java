package cinema.controller;

import cinema.controller.mapper.ResponseDtoMapper;
import cinema.dto.request.UserRegistrationRequestDto;
import cinema.dto.response.CsrfTokenResponseDto;
import cinema.dto.response.CurrentUserResponseDto;
import cinema.dto.response.UserResponseDto;
import cinema.model.User;
import cinema.service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Authentication")
public class AuthenticationController {
    private final AuthenticationService authService;
    private final ResponseDtoMapper<UserResponseDto, User> userDtoResponseMapper;

    public AuthenticationController(AuthenticationService authService,
            ResponseDtoMapper<UserResponseDto, User> userDtoResponseMapper) {
        this.authService = authService;
        this.userDtoResponseMapper = userDtoResponseMapper;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a user",
            description = "Sign in after registration.")
    // Empty requirements remove Swagger's global authentication requirement for registration.
    @SecurityRequirements
    public UserResponseDto register(@RequestBody @Valid UserRegistrationRequestDto requestDto) {
        User user = authService.register(requestDto.getEmail(), requestDto.getPassword());
        return userDtoResponseMapper.mapToDto(user);
    }

    @GetMapping("/csrf")
    @Operation(summary = "Get a CSRF token")
    // Empty requirements remove Swagger's global authentication requirement for token retrieval.
    @SecurityRequirements
    public CsrfTokenResponseDto csrf(
            @Parameter(hidden = true) @RequestAttribute("_csrf") CsrfToken csrfToken) {
        return new CsrfTokenResponseDto(csrfToken.getHeaderName(), csrfToken.getParameterName(),
                csrfToken.getToken());
    }

    @GetMapping("/me")
    @Operation(summary = "View my account and roles")
    public CurrentUserResponseDto me(@Parameter(hidden = true) Authentication authentication) {
        return new CurrentUserResponseDto(authentication.getName(),
                authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .sorted()
                        .toList());
    }
}
