package hr.tecaj.knjiznica.web.listener;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

import java.util.concurrent.atomic.AtomicInteger;

/** Prati broj aktivnih HTTP sesija (prikazuje se u podnožju stranice). */
@WebListener
public class SesijaListener implements HttpSessionListener {

    private static final AtomicInteger AKTIVNE = new AtomicInteger();

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        se.getSession().getServletContext().setAttribute("aktivneSesije", AKTIVNE.incrementAndGet());
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        se.getSession().getServletContext().setAttribute("aktivneSesije", AKTIVNE.decrementAndGet());
    }
}
