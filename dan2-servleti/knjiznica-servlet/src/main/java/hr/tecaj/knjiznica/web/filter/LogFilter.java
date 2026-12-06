package hr.tecaj.knjiznica.web.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Mjeri trajanje obrade svakog zahtjeva – primjer "cross-cutting" logike. */
@WebFilter(filterName = "logFilter", urlPatterns = "/*")
public class LogFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain) throws IOException, ServletException {
        long start = System.nanoTime();
        try {
            chain.doFilter(req, resp);
        } finally {
            HttpServletRequest r = (HttpServletRequest) req;
            HttpServletResponse s = (HttpServletResponse) resp;
            req.getServletContext().log(String.format("%s %s -> %d (%d ms)",
                    r.getMethod(), r.getRequestURI(), s.getStatus(), (System.nanoTime() - start) / 1_000_000));
        }
    }
}
