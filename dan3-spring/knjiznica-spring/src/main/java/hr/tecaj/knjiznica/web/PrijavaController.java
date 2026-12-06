package hr.tecaj.knjiznica.web;

import hr.tecaj.knjiznica.servis.KorisnikServis;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Ručna prijava preko HTTP sesije (kao u Danu 2), sada kao Spring kontroler.
 * U Danu 4 ovo ćemo u potpunosti prepustiti Spring Securityju.
 */
@Controller
public class PrijavaController {

    private final KorisnikServis korisnikServis;

    public PrijavaController(KorisnikServis korisnikServis) {
        this.korisnikServis = korisnikServis;
    }

    @GetMapping("/prijava")
    public String forma(@CookieValue(name = "korisnickoIme", required = false) String zapamcenoIme, Model model) {
        model.addAttribute("zapamcenoIme", zapamcenoIme);
        return "prijava";
    }

    @PostMapping("/prijava")
    public String prijava(@RequestParam String korisnickoIme, @RequestParam String lozinka,
                          @RequestParam(required = false) String zapamti,
                          @RequestParam(required = false) String povratak,
                          HttpServletRequest request, HttpServletResponse response, Model model) {
        if (!korisnikServis.provjeri(korisnickoIme, lozinka)) {
            model.addAttribute("greska", "Neispravno korisničko ime ili lozinka");
            model.addAttribute("zapamcenoIme", korisnickoIme);
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return "prijava";
        }
        request.getSession(true);
        request.changeSessionId();
        request.getSession().setAttribute("korisnik", korisnickoIme);

        Cookie kolacic = new Cookie("korisnickoIme", korisnickoIme);
        kolacic.setMaxAge("on".equals(zapamti) ? 7 * 24 * 3600 : 0);
        kolacic.setPath("/");
        response.addCookie(kolacic);

        if (povratak == null || !povratak.startsWith("/") || povratak.startsWith("//")) {
            povratak = "/knjige";
        }
        return "redirect:" + povratak;
    }

    @PostMapping("/odjava")
    public String odjava(HttpSession sesija) {
        sesija.invalidate();
        return "redirect:/knjige";
    }
}
