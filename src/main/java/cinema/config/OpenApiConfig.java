package cinema.config;

import cinema.dto.response.ApiErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springdoc.core.SpringDocConfigProperties;
import org.springdoc.core.SpringDocConfiguration;
import org.springdoc.core.SpringDocUIConfiguration;
import org.springdoc.core.SwaggerUiConfigParameters;
import org.springdoc.core.SwaggerUiConfigProperties;
import org.springdoc.core.SwaggerUiOAuthProperties;
import org.springdoc.core.customizers.OpenApiCustomiser;
import org.springdoc.core.providers.ObjectMapperProvider;
import org.springdoc.webmvc.core.SpringDocWebMvcConfiguration;
import org.springdoc.webmvc.ui.SwaggerConfig;
import org.springdoc.webmvc.ui.SwaggerIndexTransformer;
import org.springdoc.webmvc.ui.SwaggerWelcomeCommon;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
// Plain Spring MVC does not load springdoc Boot autoconfiguration automatically.
@Import({SpringDocConfiguration.class, SpringDocConfigProperties.class,
        SpringDocWebMvcConfiguration.class, SpringDocUIConfiguration.class,
        SwaggerConfig.class, SwaggerUiOAuthProperties.class})
public class OpenApiConfig {
    private static final String BASIC_AUTH_SCHEME = "basicAuth";
    private static final String CSRF_TOKEN_SCHEME = "csrfToken";
    private static final Set<PathItem.HttpMethod> CSRF_METHODS = Set.of(
            PathItem.HttpMethod.POST, PathItem.HttpMethod.PUT,
            PathItem.HttpMethod.PATCH, PathItem.HttpMethod.DELETE);
    private static final List<PathItem.HttpMethod> METHOD_ORDER = List.of(
            PathItem.HttpMethod.GET, PathItem.HttpMethod.HEAD, PathItem.HttpMethod.OPTIONS,
            PathItem.HttpMethod.POST, PathItem.HttpMethod.PUT, PathItem.HttpMethod.PATCH,
            PathItem.HttpMethod.DELETE, PathItem.HttpMethod.TRACE);

    @Bean
    public SwaggerUiConfigProperties swaggerUiConfigProperties() {
        SwaggerUiConfigProperties properties = new SwaggerUiConfigProperties();
        properties.setDocExpansion("list");
        properties.setLayout("BaseLayout");
        properties.setDefaultModelsExpandDepth(-1);
        properties.setFilter("true");
        properties.setDeepLinking(true);
        properties.setTryItOutEnabled(true);
        properties.setPersistAuthorization(false);
        properties.setValidatorUrl("none");
        return properties;
    }

    @Bean
    public SwaggerIndexTransformer indexPageTransformer(SwaggerUiConfigProperties properties,
            SwaggerUiOAuthProperties oauthProperties, SwaggerUiConfigParameters parameters,
            SwaggerWelcomeCommon welcome, ObjectMapperProvider objectMapperProvider) {
        return new SwaggerUiTransformer(properties, oauthProperties, parameters,
                welcome, objectMapperProvider);
    }

    @Bean
    public OpenApiCustomiser demoPathOrder() {
        return openApi -> {
            Paths paths = openApi.getPaths();
            if (paths == null) {
                return;
            }
            // Swagger's method sorter is alphabetical (DELETE first); keep schema order.
            Map<String, PathItem> orderedPaths = new LinkedHashMap<>();
            paths.entrySet().stream()
                    .sorted(Comparator.comparingInt(
                            (Map.Entry<String, PathItem> entry) ->
                                    firstMethodOrder(entry.getValue()))
                            .thenComparing(Map.Entry::getKey))
                    .forEach(entry -> orderedPaths.put(entry.getKey(), entry.getValue()));
            paths.clear();
            paths.putAll(orderedPaths);
        };
    }

    @Bean
    public OpenApiCustomiser apiErrorResponses() {
        return openApi -> {
            Components components = openApi.getComponents();
            ModelConverters.getInstance().read(ApiErrorResponse.class)
                    .forEach(components::addSchemas);
            MediaType json = new MediaType().schema(
                    new Schema<>().$ref("#/components/schemas/ApiErrorResponse"));
            components.addResponses("ApiError", new ApiResponse().description("Request failed")
                    .content(new Content().addMediaType("application/json", json)));
            openApi.getPaths().values().forEach(path -> path.readOperations().forEach(operation -> {
                operation.getResponses().addApiResponse("406",
                        new ApiResponse().description("No acceptable response format"));
                operation.getResponses().addApiResponse("default",
                        new ApiResponse().$ref("#/components/responses/ApiError"));
            }));
        };
    }

    @Bean
    public OpenApiCustomiser csrfSecurityRequirements() {
        return openApi -> {
            Paths paths = openApi.getPaths();
            if (paths == null) {
                return;
            }
            paths.values().forEach(path -> path.readOperationsMap().forEach((method, operation) -> {
                if (CSRF_METHODS.contains(method)) {
                    SecurityRequirement csrf = new SecurityRequirement().addList(CSRF_TOKEN_SCHEME);
                    if (operation.getSecurity() == null) {
                        // The browser supplies the session cookie when Basic is omitted.
                        SecurityRequirement basicWithCsrf = new SecurityRequirement()
                                .addList(BASIC_AUTH_SCHEME).addList(CSRF_TOKEN_SCHEME);
                        operation.setSecurity(List.of(basicWithCsrf, csrf));
                    } else if (operation.getSecurity().isEmpty()) {
                        // Registration opts out of Basic and has an empty security list.
                        operation.setSecurity(List.of(csrf));
                    }
                }
            }));
        };
    }

    @Bean
    public OpenAPI cinemaOpenApi() {
        return new OpenAPI()
                .info(new Info().title("Cinema API").version("1.0-SNAPSHOT")
                        .description("""
                                [Sign in](../login) · [Sign out](../logout)

                                Sign in with your email, or use **Authorize** for HTTP Basic. \
                                Check your active account with **GET /me**.

                                **Switch accounts**\s\s
                                Sign in again or change Basic credentials in **Authorize**. \
                                Send a request with the new credentials to switch the account \
                                in your current session.

                                **End your session**\s\s
                                Use **Sign out** to end your session. \
                                **Authorize → Logout** for basicAuth only clears the saved \
                                credentials in Swagger. Any existing sign-in stays active. \
                                To stay signed out, clear Basic credentials before **Sign out**.

                                **Use a CSRF token**\s\s
                                For state-changing requests, run **GET /csrf** \
                                and enter the token under csrfToken in **Authorize**. \
                                Protected operations also require a signed-in session or Basic. \
                                Get a fresh token after form sign-in, after Basic authenticates \
                                an anonymous session, or when the session ends. Switching Basic \
                                accounts in an authenticated session keeps the token valid."""))
                .tags(List.of(
                        new Tag().name("Authentication"),
                        new Tag().name("Movies"),
                        new Tag().name("Cinema halls"),
                        new Tag().name("Movie sessions"),
                        new Tag().name("Shopping cart"),
                        new Tag().name("Orders"),
                        new Tag().name("Users")))
                .components(new Components()
                        .addSecuritySchemes(BASIC_AUTH_SCHEME,
                                new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")
                                        .description("Enter your email in the Username field."))
                        .addSecuritySchemes(CSRF_TOKEN_SCHEME,
                                new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER).name("X-CSRF-TOKEN")
                                        .description("Paste the token returned by GET /csrf.")))
                .addSecurityItem(new SecurityRequirement().addList(BASIC_AUTH_SCHEME));
    }

    private static int firstMethodOrder(PathItem path) {
        return path.readOperationsMap().keySet().stream()
                .mapToInt(METHOD_ORDER::indexOf)
                .min()
                .orElse(METHOD_ORDER.size());
    }
}
