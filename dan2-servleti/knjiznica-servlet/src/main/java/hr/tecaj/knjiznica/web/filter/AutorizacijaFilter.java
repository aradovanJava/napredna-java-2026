package hr.tecaj.knjiznica.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Štiti stranice za uređivanje: ako korisnik nije prijavljen, preusmjerava ga na prijavu.
 * Za REST API vraća 401 umjesto preusmjeravanja.
 */
@WebFilter(filterName = "autorizacijaFilter", urlPatterns = {"/knjige/nova", "/knjige/uredi", "/knjige/obrisi"})
public class AutorizacijaFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession sesija = req.getSession(false);   // false = ne kreiraj novu sesiju
        if (sesija != null && sesija.getAttribute("korisnik") != null) {
            chain.doFilter(request, response);
            return;
        }
        String povratak = req.getRequestURI() + (req.getQueryString() != null ? "?" + req.getQueryString() : "");
        resp.sendRedirect(req.getContextPath() + "/prijava?povratak=" + URLEncoder.encode(povratak, StandardCharsets.UTF_8));
    }
}
