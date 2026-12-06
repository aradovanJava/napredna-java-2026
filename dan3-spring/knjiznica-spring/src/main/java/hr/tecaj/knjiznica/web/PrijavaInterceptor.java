package hr.tecaj.knjiznica.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Ekvivalent AutorizacijaFilter-a iz Dana 2. */
public class PrijavaInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
        HttpSession sesija = req.getSession(false);
        if (sesija != null && sesija.getAttribute("korisnik") != null) {
            return true;   // nastavi prema kontroleru
        }
        String povratak = req.getRequestURI();
        resp.sendRedirect(req.getContextPath() + "/prijava?povratak=" + URLEncoder.encode(povratak, StandardCharsets.UTF_8));
        return false;      // prekini obradu
    }
}
