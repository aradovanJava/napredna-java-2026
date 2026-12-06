package hr.tecaj.knjiznica.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;

import java.io.IOException;

/** Postavlja UTF-8 kodiranje za sve zahtjeve i odgovore (hrvatski znakovi!). */
@WebFilter(filterName = "kodiranjeFilter", urlPatterns = "/*")
public class KodiranjeFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain) throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        chain.doFilter(req, resp);
    }
}
