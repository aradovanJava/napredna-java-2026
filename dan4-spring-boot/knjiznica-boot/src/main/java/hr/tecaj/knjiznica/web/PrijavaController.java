package hr.tecaj.knjiznica.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Samo prikaz forme – provjeru korisnika i lozinke obavlja Spring Security. */
@Controller
public class PrijavaController {

    @GetMapping("/prijava")
    public String prijava() {
        return "prijava";
    }

    @GetMapping("/")
    public String pocetna() {
        return "redirect:/knjige";
    }
}
