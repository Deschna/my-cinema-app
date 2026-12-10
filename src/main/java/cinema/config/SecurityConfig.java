package cinema.config;

import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

import cinema.security.JsonAccessDeniedHandler;
import cinema.security.JsonAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JsonAuthenticationEntryPoint authenticationEntryPoint;
    private final JsonAccessDeniedHandler accessDeniedHandler;

    public SecurityConfig(JsonAuthenticationEntryPoint authenticationEntryPoint,
                          JsonAccessDeniedHandler accessDeniedHandler) {
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    // Spring Security uses the existing UserDetailsService and PasswordEncoder beans.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Mask tokens shown to clients to protect them in compressed responses.
        XorCsrfTokenRequestAttributeHandler csrfRequestHandler =
                new XorCsrfTokenRequestAttributeHandler();
        // Spring Security 5.8 otherwise loads the token on every request to learn this name.
        csrfRequestHandler.setCsrfRequestAttributeName("_csrf");
        // Use explicit Ant matchers because MVC is configured in a separate child context.
        http.authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(
                                antMatcher(HttpMethod.GET, "/swagger-ui.html"),
                                antMatcher(HttpMethod.GET, "/swagger-ui/**"),
                                antMatcher(HttpMethod.GET, "/v3/api-docs/**"),
                                antMatcher(HttpMethod.GET, "/ui/css/**"),
                                antMatcher(HttpMethod.GET, "/csrf"),
                                antMatcher(HttpMethod.GET, "/logout"),
                                antMatcher(HttpMethod.HEAD, "/swagger-ui.html"),
                                antMatcher(HttpMethod.HEAD, "/swagger-ui/**"),
                                antMatcher(HttpMethod.HEAD, "/v3/api-docs/**"),
                                antMatcher(HttpMethod.HEAD, "/ui/css/**"),
                                antMatcher(HttpMethod.HEAD, "/csrf"),
                                antMatcher(HttpMethod.HEAD, "/logout")).permitAll()
                        .requestMatchers(antMatcher(HttpMethod.POST, "/register")).permitAll()
                        .requestMatchers(
                                antMatcher(HttpMethod.GET, "/"),
                                antMatcher(HttpMethod.HEAD, "/"),
                                antMatcher(HttpMethod.GET, "/me"),
                                antMatcher(HttpMethod.HEAD, "/me"))
                        .authenticated()
                        .requestMatchers(
                                antMatcher(HttpMethod.GET, "/movies"),
                                antMatcher(HttpMethod.GET, "/cinema-halls"),
                                antMatcher(HttpMethod.GET, "/movie-sessions/available"))
                        .hasAnyRole("ADMIN", "USER")
                        .requestMatchers(
                                antMatcher(HttpMethod.HEAD, "/movies"),
                                antMatcher(HttpMethod.HEAD, "/cinema-halls"),
                                antMatcher(HttpMethod.HEAD, "/movie-sessions/available"))
                        .hasAnyRole("ADMIN", "USER")
                        .requestMatchers(
                                antMatcher(HttpMethod.GET, "/movie-sessions"),
                                antMatcher(HttpMethod.HEAD, "/movie-sessions"),
                                antMatcher(HttpMethod.POST, "/movies"),
                                antMatcher(HttpMethod.POST, "/cinema-halls"),
                                antMatcher(HttpMethod.POST, "/movie-sessions"))
                        .hasRole("ADMIN")
                        .requestMatchers(antMatcher(HttpMethod.PUT, "/movie-sessions/{id}"))
                        .hasRole("ADMIN")
                        .requestMatchers(antMatcher(HttpMethod.DELETE, "/movie-sessions/{id}"))
                        .hasRole("ADMIN")
                        .requestMatchers(antMatcher(HttpMethod.GET, "/users/by-email"))
                        .hasRole("ADMIN")
                        .requestMatchers(antMatcher(HttpMethod.HEAD, "/users/by-email"))
                        .hasRole("ADMIN")
                        .requestMatchers(
                                antMatcher(HttpMethod.GET, "/orders"),
                                antMatcher(HttpMethod.GET, "/shopping-carts/by-user"))
                        .hasRole("USER")
                        .requestMatchers(
                                antMatcher(HttpMethod.HEAD, "/orders"),
                                antMatcher(HttpMethod.HEAD, "/shopping-carts/by-user"))
                        .hasRole("USER")
                        .requestMatchers(antMatcher(HttpMethod.POST, "/orders/complete"))
                        .hasRole("USER")
                        .requestMatchers(
                                antMatcher(HttpMethod.POST, "/shopping-carts/movie-sessions"))
                        .hasRole("USER")
                        .requestMatchers(
                                antMatcher(HttpMethod.DELETE, "/shopping-carts/tickets/{ticketId}"))
                        .hasRole("USER")
                        .anyRequest().denyAll())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/swagger-ui.html", true)
                        .permitAll())
                // GET shows the confirmation page; only POST ends the session.
                .logout(logout -> logout
                        .logoutRequestMatcher(antMatcher(HttpMethod.POST, "/logout"))
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                .httpBasic(basic -> basic.authenticationEntryPoint(authenticationEntryPoint))
                .exceptionHandling(exceptions -> exceptions
                        .accessDeniedHandler(accessDeniedHandler))
                .csrf(csrf -> csrf.csrfTokenRequestHandler(csrfRequestHandler));
        return http.build();
    }
}
