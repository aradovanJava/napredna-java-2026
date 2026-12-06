package hr.tecaj.knjiznica.config;

import jakarta.servlet.Filter;
import org.springframework.web.filter.CharacterEncodingFilter;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

/**
 * Zamjena za web.xml: servlet kontejner (preko SpringServletContainerInitializer-a)
 * pronalazi ovu klasu i registrira DispatcherServlet – jedini servlet aplikacije
 * (Front Controller), koji zahtjeve prosljeđuje odgovarajućim @Controller metodama.
 */
public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    /** "Root" kontekst: servisi, repozitoriji, DataSource, transakcije. */
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[]{RootConfig.class};
    }

    /** Web kontekst DispatcherServleta: kontroleri, view resolveri, interceptori. */
    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[]{WebConfig.class};
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }

    /** Filteri se i dalje koriste – Spring nudi gotove (npr. za kodiranje znakova). */
    @Override
    protected Filter[] getServletFilters() {
        return new Filter[]{new CharacterEncodingFilter("UTF-8", true)};
    }
}
