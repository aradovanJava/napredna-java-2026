package hr.tecaj.knjiznica.api;

import hr.tecaj.knjiznica.dao.KnjigaDao;
import hr.tecaj.knjiznica.model.Knjiga;
import hr.tecaj.knjiznica.servis.ValidatorKnjige;
import hr.tecaj.knjiznica.web.listener.AplikacijaListener;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;

/**
 * Jednostavan REST API nad istim podacima:
 *   GET    /api/knjige          – sve knjige (opcionalno ?pojam=)
 *   GET    /api/knjige/{id}     – jedna knjiga
 *   POST   /api/knjige          – nova knjiga (JSON u tijelu zahtjeva)
 *   DELETE /api/knjige/{id}     – brisanje
 * Serijalizaciju u JSON radimo ručno pomoću Jacksona.
 */
@WebServlet("/api/knjige/*")
public class KnjigaApiServlet extends HttpServlet {

    private final JsonMapper json = JsonMapper.builder().build();
    private KnjigaDao dao;
    private ValidatorKnjige validator;

    @Override
    public void init() {
        dao = (KnjigaDao) getServletContext().getAttribute(AplikacijaListener.KNJIGA_DAO);
        validator = (ValidatorKnjige) getServletContext().getAttribute(AplikacijaListener.VALIDATOR);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = idIzPutanje(req);
        if (id == null) {
            String pojam = req.getParameter("pojam");
            posalji(resp, 200, pojam == null ? dao.dohvatiSve() : dao.trazi(pojam));
        } else {
            dao.dohvati(id).ifPresentOrElse(
                    k -> posalji(resp, 200, k),
                    () -> posalji(resp, 404, Map.of("greska", "Knjiga " + id + " ne postoji")));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Knjiga k = json.readValue(req.getInputStream(), Knjiga.class);
            k.setId(null);
            Map<String, String> greske = validator.validiraj(k);
            if (!greske.isEmpty()) {
                posalji(resp, 400, greske);
                return;
            }
            Knjiga spremljena = dao.spremi(k);
            resp.setHeader("Location", req.getContextPath() + "/api/knjige/" + spremljena.getId());
            posalji(resp, 201, spremljena);
        } catch (JacksonException e) {
            posalji(resp, 400, Map.of("greska", "Neispravan JSON"));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) {
        Long id = idIzPutanje(req);
        if (id != null && dao.obrisi(id)) {
            resp.setStatus(204);
        } else {
            posalji(resp, 404, Map.of("greska", "Knjiga ne postoji"));
        }
    }

    private Long idIzPutanje(HttpServletRequest req) {
        String p = req.getPathInfo();
        if (p == null || p.equals("/")) {
            return null;
        }
        try {
            return Long.parseLong(p.substring(1));
        } catch (NumberFormatException e) {
            return -1L;
        }
    }

    private void posalji(HttpServletResponse resp, int status, Object tijelo) {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        try {
            json.writeValue(resp.getOutputStream(), tijelo);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
