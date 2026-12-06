package hr.tecaj.knjiznica.web;

import hr.tecaj.knjiznica.dao.KnjigaDao;
import hr.tecaj.knjiznica.model.Knjiga;
import hr.tecaj.knjiznica.servis.ValidatorKnjige;
import hr.tecaj.knjiznica.web.listener.AplikacijaListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/**
 * Jedan servlet za sve operacije nad knjigama ("front controller" za /knjige/*).
 * Usmjeravanje (routing) radimo ručno prema getPathInfo() – u Spring MVC-u
 * to obavljaju anotacije @GetMapping/@PostMapping.
 */
@WebServlet(urlPatterns = {"/knjige", "/knjige/*"})
public class KnjigaServlet extends HttpServlet {

    private KnjigaDao dao;
    private ValidatorKnjige validator;

    @Override
    public void init() {
        dao = (KnjigaDao) getServletContext().getAttribute(AplikacijaListener.KNJIGA_DAO);
        validator = (ValidatorKnjige) getServletContext().getAttribute(AplikacijaListener.VALIDATOR);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String put = req.getPathInfo() == null ? "/" : req.getPathInfo();
        switch (put) {
            case "/" -> popis(req, resp);
            case "/detalji" -> detalji(req, resp);
            case "/nova" -> prikaziFormu(req, resp, new Knjiga(), Map.of());
            case "/uredi" -> {
                Knjiga k = dohvatiIliNull(req);
                if (k == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Knjiga ne postoji");
                } else {
                    prikaziFormu(req, resp, k, Map.of());
                }
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String put = req.getPathInfo() == null ? "/" : req.getPathInfo();
        switch (put) {
            case "/nova", "/uredi" -> spremi(req, resp);
            case "/obrisi" -> {
                dao.obrisi(Long.parseLong(req.getParameter("id")));
                req.getSession().setAttribute("poruka", "Knjiga je obrisana.");
                // POST-Redirect-GET uzorak: nakon izmjene uvijek preusmjeri
                resp.sendRedirect(req.getContextPath() + "/knjige");
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void popis(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pojam = req.getParameter("pojam");
        req.setAttribute("knjige", pojam == null || pojam.isBlank() ? dao.dohvatiSve() : dao.trazi(pojam));
        req.setAttribute("pojam", pojam);
        prenesiPoruku(req);
        // forward: zahtjev se interno prosljeđuje JSP-u (URL u pregledniku se ne mijenja)
        req.getRequestDispatcher("/WEB-INF/jsp/knjige.jsp").forward(req, resp);
    }

    private void detalji(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Knjiga k = dohvatiIliNull(req);
        if (k == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Knjiga ne postoji");
            return;
        }
        // Kolačić pamti zadnju pregledanu knjigu (30 dana)
        Cookie kolacic = new Cookie("zadnjaKnjiga", String.valueOf(k.getId()));
        kolacic.setMaxAge(30 * 24 * 3600);
        kolacic.setHttpOnly(true);
        kolacic.setPath("/");
        resp.addCookie(kolacic);
        req.setAttribute("knjiga", k);
        req.getRequestDispatcher("/WEB-INF/jsp/detalji.jsp").forward(req, resp);
    }

    private void spremi(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Knjiga k = new Knjiga();
        String id = req.getParameter("id");
        if (id != null && !id.isBlank()) {
            k.setId(Long.parseLong(id));
        }
        k.setNaslov(req.getParameter("naslov"));
        k.setAutor(req.getParameter("autor"));
        k.setIsbn(req.getParameter("isbn"));
        try {
            k.setGodinaIzdanja(Integer.parseInt(req.getParameter("godinaIzdanja")));
        } catch (NumberFormatException e) {
            k.setGodinaIzdanja(null);
        }
        Map<String, String> greske = validator.validiraj(k);
        if (!greske.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            prikaziFormu(req, resp, k, greske);
            return;
        }
        dao.spremi(k);
        req.getSession().setAttribute("poruka", "Knjiga \"" + k.getNaslov() + "\" je spremljena.");
        resp.sendRedirect(req.getContextPath() + "/knjige/detalji?id=" + k.getId());
    }

    private void prikaziFormu(HttpServletRequest req, HttpServletResponse resp, Knjiga k, Map<String, String> greske)
            throws ServletException, IOException {
        req.setAttribute("knjiga", k);
        req.setAttribute("greske", greske);
        req.getRequestDispatcher("/WEB-INF/jsp/forma.jsp").forward(req, resp);
    }

    private Knjiga dohvatiIliNull(HttpServletRequest req) {
        try {
            return dao.dohvati(Long.parseLong(req.getParameter("id"))).orElse(null);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** "Flash" poruka: prenosi se kroz sesiju preko jednog preusmjeravanja. */
    private void prenesiPoruku(HttpServletRequest req) {
        var sesija = req.getSession(false);
        if (sesija != null && sesija.getAttribute("poruka") != null) {
            req.setAttribute("poruka", sesija.getAttribute("poruka"));
            sesija.removeAttribute("poruka");
        }
    }
}
