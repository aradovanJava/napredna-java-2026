package hr.tecaj.knjiznica.web.listener;

import hr.tecaj.knjiznica.dao.BazaPodataka;
import hr.tecaj.knjiznica.dao.JdbcKnjigaDao;
import hr.tecaj.knjiznica.servis.KorisnikServis;
import hr.tecaj.knjiznica.servis.ValidatorKnjige;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.h2.jdbcx.JdbcConnectionPool;

/**
 * ServletContextListener se izvodi pri pokretanju i gašenju aplikacije.
 * Ovdje "ručno" kreiramo sve objekte i povezujemo ih (ručni dependency injection)
 * te ih spremamo u ServletContext kako bi ih servleti mogli dohvatiti.
 * U Springu će ovaj posao preuzeti IoC kontejner.
 */
@WebListener
public class AplikacijaListener implements ServletContextListener {

    public static final String KNJIGA_DAO = "knjigaDao";
    public static final String VALIDATOR = "validatorKnjige";
    public static final String KORISNIK_SERVIS = "korisnikServis";
    private static final String POOL = "connectionPool";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        JdbcConnectionPool pool = BazaPodataka.kreiraj("knjiznica");
        ctx.setAttribute(POOL, pool);
        ctx.setAttribute(KNJIGA_DAO, new JdbcKnjigaDao(pool));
        ctx.setAttribute(VALIDATOR, new ValidatorKnjige());
        ctx.setAttribute(KORISNIK_SERVIS, new KorisnikServis());
        ctx.log("Aplikacija Knjižnica je pokrenuta – baza inicijalizirana");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (sce.getServletContext().getAttribute(POOL) instanceof JdbcConnectionPool pool) {
            pool.dispose();
        }
        sce.getServletContext().log("Aplikacija Knjižnica je zaustavljena");
    }
}
