package hr.tecaj.knjiznica.web;

import hr.tecaj.knjiznica.model.Knjiga;
import hr.tecaj.knjiznica.servis.KnjigaServis;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Isti funkcionalni opseg kao KnjigaServlet iz Dana 2, ali:
 *  - routing je deklarativan (@GetMapping, @PostMapping, @PathVariable)
 *  - parametri se automatski pretvaraju i vežu na objekt (@ModelAttribute)
 *  - validacija je deklarativna (@Valid + BindingResult)
 *  - flash poruke preko RedirectAttributes
 */
@Controller
@RequestMapping("/knjige")
public class KnjigaController {

    private final KnjigaServis servis;

    public KnjigaController(KnjigaServis servis) {
        this.servis = servis;
    }

    @GetMapping
    public String popis(@RequestParam(required = false) String pojam,
                        @CookieValue(name = "zadnjaKnjiga", required = false) String zadnjaKnjiga,
                        Model model) {
        model.addAttribute("knjige", servis.trazi(pojam));
        model.addAttribute("pojam", pojam);
        model.addAttribute("zadnjaKnjiga", zadnjaKnjiga);
        return "knjige";   // logički naziv pogleda -> /WEB-INF/jsp/knjige.jsp
    }

    @GetMapping("/{id}")
    public String detalji(@PathVariable long id, Model model, HttpServletResponse response) {
        model.addAttribute("knjiga", servis.dohvati(id));
        Cookie kolacic = new Cookie("zadnjaKnjiga", String.valueOf(id));
        kolacic.setMaxAge(30 * 24 * 3600);
        kolacic.setHttpOnly(true);
        kolacic.setPath("/");
        response.addCookie(kolacic);
        return "detalji";
    }

    @GetMapping("/nova")
    public String novaForma(Model model) {
        model.addAttribute("knjiga", new Knjiga());
        return "forma";
    }

    @PostMapping("/nova")
    public String spremiNovu(@Valid @ModelAttribute("knjiga") Knjiga knjiga, BindingResult rezultat,
                             RedirectAttributes flash) {
        return spremi(knjiga, rezultat, flash);
    }

    @GetMapping("/{id}/uredi")
    public String urediForma(@PathVariable long id, Model model) {
        model.addAttribute("knjiga", servis.dohvati(id));
        return "forma";
    }

    @PostMapping("/{id}/uredi")
    public String spremiIzmjene(@PathVariable long id, @Valid @ModelAttribute("knjiga") Knjiga knjiga,
                                BindingResult rezultat, RedirectAttributes flash) {
        knjiga.setId(id);
        return spremi(knjiga, rezultat, flash);
    }

    @PostMapping("/{id}/obrisi")
    public String obrisi(@PathVariable long id, RedirectAttributes flash) {
        servis.obrisi(id);
        flash.addFlashAttribute("poruka", "Knjiga je obrisana.");
        return "redirect:/knjige";
    }

    private String spremi(Knjiga knjiga, BindingResult rezultat, RedirectAttributes flash) {
        if (rezultat.hasErrors()) {
            return "forma";
        }
        Knjiga spremljena = servis.spremi(knjiga);
        flash.addFlashAttribute("poruka", "Knjiga \"" + spremljena.getNaslov() + "\" je spremljena.");
        return "redirect:/knjige/" + spremljena.getId();   // POST-Redirect-GET
    }
}
