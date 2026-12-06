package hr.tecaj.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalTime;

/**
 * Najjednostavniji servlet: na GET zahtjev vraća HTML.
 * Primjer: http://localhost:8080/pozdrav?ime=Ana
 */
@WebServlet(name = "pozdravServlet", urlPatterns = "/pozdrav")
public class PozdravServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String ime = req.getParameter("ime");
        if (ime == null || ime.isBlank()) {
            ime = "svijete";
        }
        resp.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html><html><head><title>Pozdrav</title></head><body>");
            out.printf("<h1>Pozdrav, %s!</h1>%n", escape(ime));
            out.printf("<p>Vrijeme na poslužitelju: %s</p>%n", LocalTime.now().withNano(0));
            out.printf("<p>Metoda: %s, URI: %s, Klijent: %s</p>%n",
                    req.getMethod(), req.getRequestURI(), req.getRemoteAddr());
            out.println("<p><a href='/'>Natrag</a></p></body></html>");
        }
    }

    /** Uvijek escapirajte korisnički unos (zaštita od XSS-a)! */
    static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
