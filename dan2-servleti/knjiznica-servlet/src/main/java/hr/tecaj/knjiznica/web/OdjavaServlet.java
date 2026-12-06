package hr.tecaj.knjiznica.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/odjava")
public class OdjavaServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession sesija = req.getSession(false);
        if (sesija != null) {
            sesija.invalidate();   // uništava sesiju i sve njezine atribute
        }
        resp.sendRedirect(req.getContextPath() + "/knjige");
    }
}
