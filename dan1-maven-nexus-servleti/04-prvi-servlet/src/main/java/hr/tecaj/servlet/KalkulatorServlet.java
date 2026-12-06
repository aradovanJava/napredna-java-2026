package hr.tecaj.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Obrada HTML forme metodom POST i statusni kodovi odgovora.
 */
@WebServlet("/kalkulator")
public class KalkulatorServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("text/plain;charset=UTF-8");
        try {
            double a = Double.parseDouble(req.getParameter("a"));
            double b = Double.parseDouble(req.getParameter("b"));
            String op = req.getParameter("op");
            double rezultat = switch (op) {
                case "+" -> a + b;
                case "-" -> a - b;
                case "*" -> a * b;
                case "/" -> a / b;
                default -> throw new IllegalArgumentException("Nepoznata operacija: " + op);
            };
            resp.getWriter().printf("%s %s %s = %s%n", a, op, b, rezultat);
        } catch (NullPointerException | IllegalArgumentException e) {
            // 400 Bad Request – klijent je poslao neispravne podatke
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Neispravan unos: " + e.getMessage());
        }
    }
}
