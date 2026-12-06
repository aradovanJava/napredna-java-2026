package hr.tecaj.knjiznica.config;

import hr.tecaj.knjiznica.web.PrijavaInterceptor;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.Validator;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.config.annotation.*;

/**
 * Konfiguracija Spring MVC-a.
 */
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = {"hr.tecaj.knjiznica.web", "hr.tecaj.knjiznica.api"})
public class WebConfig implements WebMvcConfigurer {

    private final LocalValidatorFactoryBean validator;

    public WebConfig(LocalValidatorFactoryBean validator) {
        this.validator = validator;
    }

    /** Logički naziv pogleda "knjige" -> /WEB-INF/jsp/knjige.jsp */
    @Override
    public void configureViewResolvers(ViewResolverRegistry registry) {
        registry.jsp("/WEB-INF/jsp/", ".jsp");
    }

    /** Statički resursi (CSS) se poslužuju izravno. */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/css/**").addResourceLocations("/css/");
    }

    /** Jednostavni kontroleri bez logike. */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/", "/knjige");
    }

    /** Interceptor = Spring MVC ekvivalent servlet filtera, ali sa znanjem o kontroleru. */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new PrijavaInterceptor())
                .addPathPatterns("/knjige/nova", "/knjige/*/uredi", "/knjige/*/obrisi");
    }

    @Override
    public Validator getValidator() {
        return validator;
    }
}
