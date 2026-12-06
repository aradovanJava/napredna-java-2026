package hr.tecaj.knjiznica.web;

import hr.tecaj.knjiznica.servis.KorisnikServis;
import hr.tecaj.knjiznica.web.listener.AplikacijaListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/** Prijava korisnika: provjera lozinke i spremanje korisnika u HTTP sesiju. */
@WebServlet("/prijava")
public class PrijavaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Ako postoji kolačić s korisničkim imenom, predpopunimo formu
        if (req.getCookies() != null) {
            for (Cookie c : req.getCookies()) {
                if ("korisnickoIme".equals(c.getName())) {
                    req.setAttribute("zapamcenoIme", c.getValue());
                }
            }
        }
        req.getRequestDispatcher("/WEB-INF/jsp/prijava.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        KorisnikServis servis = (KorisnikServis) getServletContext().getAttribute(AplikacijaListener.KORISNIK_SERVIS);
        String ime = req.getParameter("korisnickoIme");
        String lozinka = req.getParameter("lozinka");

        if (!servis.provjeri(ime, lozinka)) {
            req.setAttribute("greska", "Neispravno korisničko ime ili lozinka");
            req.setAttribute("zapamcenoIme", ime);
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            req.getRequestDispatcher("/WEB-INF/jsp/prijava.jsp").forward(req, resp);
            return;
        }
        // Zaštita od "session fixation" napada: nakon prijave mijenjamo ID sesije
        req.getSession(true);
        req.changeSessionId();
        req.getSession().setAttribute("korisnik", ime);

        Cookie kolacic = new Cookie("korisnickoIme", ime);
        kolacic.setMaxAge("on".equals(req.getParameter("zapamti")) ? 7 * 24 * 3600 : 0);
        kolacic.setPath("/");
        resp.addCookie(kolacic);

        String povratak = req.getParameter("povratak");
        // dopuštamo samo relativne putanje (zaštita od "open redirect" ranjivosti)
        if (povratak == null || !povratak.startsWith("/") || povratak.startsWith("//")) {
            povratak = req.getContextPath() + "/knjige";
        }
        resp.sendRedirect(povratak);
    }
}
