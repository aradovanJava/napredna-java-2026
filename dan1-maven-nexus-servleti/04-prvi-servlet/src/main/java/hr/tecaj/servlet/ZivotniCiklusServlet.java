package hr.tecaj.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebInitParam;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Demonstracija životnog ciklusa servleta: init() -> service() (više puta) -> destroy().
 * Pratite ispis u konzoli dok osvježavate stranicu.
 * VAŽNO: postoji JEDNA instanca servleta za sve zahtjeve -> polja moraju biti thread-safe.
 */
@WebServlet(urlPatterns = "/ciklus", loadOnStartup = 1,
        initParams = @WebInitParam(name = "poruka", value = "Inicijalni parametar iz anotacije"))
public class ZivotniCiklusServlet extends HttpServlet {

    private final AtomicInteger brojZahtjeva = new AtomicInteger();
    private String poruka;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        poruka = config.getInitParameter("poruka");
        System.out.println(">>> init() – servlet je kreiran, poruka = " + poruka);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int n = brojZahtjeva.incrementAndGet();
        System.out.println(">>> service()/doGet() – zahtjev br. " + n + " na dretvi " + Thread.currentThread().getName());
        resp.setContentType("text/plain;charset=UTF-8");
        resp.getWriter().printf("Zahtjev br. %d%nInit parametar: %s%nKontekst parametar: %s%n",
                n, poruka, getServletContext().getInitParameter("tecaj"));
    }

    @Override
    public void destroy() {
        System.out.println(">>> destroy() – servlet se uklanja");
    }
}
