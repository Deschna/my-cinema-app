package cinema.config;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import javax.validation.Validator;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.lang.NonNull;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.DelegatingWebMvcConfiguration;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.FixedLocaleResolver;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

@Configuration
@ComponentScan(basePackages = "cinema.controller")
@Import({WebConfig.MvcInfrastructure.class, OpenApiConfig.class})
public class WebConfig implements WebMvcConfigurer {
    private final Clock clock;

    public WebConfig(Clock clock) {
        this.clock = clock;
    }

    // Use ISO 8601 strings in responses and reject offsets that LocalDateTime cannot represent.
    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        for (HttpMessageConverter<?> converter : converters) {
            if (converter instanceof MappingJackson2HttpMessageConverter json) {
                ObjectMapper mapper = json.getObjectMapper();
                mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
                mapper.configOverride(LocalDateTime.class)
                        .setFormat(JsonFormat.Value.forLeniency(false));
            }
        }
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/", "/swagger-ui.html");
        registry.addViewController("/login").setViewName("security/login");
        registry.addViewController("/logout").setViewName("security/logout");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/ui/css/**")
                .addResourceLocations("/WEB-INF/ui/css/");
    }

    @Bean
    public InternalResourceViewResolver securityViewResolver() {
        InternalResourceViewResolver resolver = new InternalResourceViewResolver();
        resolver.setPrefix("/WEB-INF/ui/");
        resolver.setSuffix(".jsp");
        resolver.setViewNames("security/*");
        return resolver;
    }

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        // Match the exact paths used by the Security rules, without an optional trailing slash.
        configurer.setUseTrailingSlashMatch(false);
    }

    // Spring MVC creates a validator for @RequestBody DTOs automatically. We declare one
    // explicitly so MethodValidationPostProcessor validates @RequestParam and @PathVariable
    // with the same configuration. ParameterMessageInterpolator is used because Java EL is
    // not included in the project and is unnecessary for our validation messages.
    @Bean
    public LocalValidatorFactoryBean validator() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.setConfigurationInitializer(config -> config.clockProvider(() -> clock));
        validator.setMessageInterpolator(new ParameterMessageInterpolator());
        return validator;
    }

    @Bean
    public static MethodValidationPostProcessor methodValidationPostProcessor(
            Validator validator) {
        MethodValidationPostProcessor postProcessor = new MethodValidationPostProcessor();
        postProcessor.setValidator(validator);
        return postProcessor;
    }

    @Override
    public org.springframework.validation.Validator getValidator() {
        return validator();
    }

    @Configuration
    public static class MvcInfrastructure extends DelegatingWebMvcConfiguration {
        @Bean
        @Override
        @NonNull
        public LocaleResolver localeResolver() {
            return new FixedLocaleResolver(Locale.ENGLISH);
        }
    }
}
