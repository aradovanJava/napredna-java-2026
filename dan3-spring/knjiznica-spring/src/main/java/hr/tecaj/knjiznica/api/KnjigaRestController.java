package hr.tecaj.knjiznica.api;

import hr.tecaj.knjiznica.model.Knjiga;
import hr.tecaj.knjiznica.servis.KnjigaNijePronadenaException;
import hr.tecaj.knjiznica.servis.KnjigaServis;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST API – usporedite s KnjigaApiServlet iz Dana 2:
 * nema ručnog parsiranja putanje ni ručne serijalizacije JSON-a.
 */
@RestController
@RequestMapping("/api/knjige")
public class KnjigaRestController {

    private final KnjigaServis servis;

    public KnjigaRestController(KnjigaServis servis) {
        this.servis = servis;
    }

    @GetMapping
    public List<Knjiga> sve(@RequestParam(required = false) String pojam) {
        return servis.trazi(pojam);
    }

    @GetMapping("/{id}")
    public Knjiga jedna(@PathVariable long id) {
        return servis.dohvati(id);
    }

    @PostMapping
    public ResponseEntity<Knjiga> nova(@Valid @RequestBody Knjiga knjiga) {
        knjiga.setId(null);
        Knjiga spremljena = servis.spremi(knjiga);
        URI lokacija = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(spremljena.getId()).toUri();
        return ResponseEntity.created(lokacija).body(spremljena);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void obrisi(@PathVariable long id) {
        servis.obrisi(id);
    }

    /** RFC 9457 "Problem Details" odgovor za nepostojeću knjigu. */
    @ExceptionHandler(KnjigaNijePronadenaException.class)
    public ProblemDetail nijePronadena(KnjigaNijePronadenaException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail neispravniPodaci(MethodArgumentNotValidException e) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Neispravni podaci");
        e.getBindingResult().getFieldErrors()
                .forEach(g -> pd.setProperty(g.getField(), g.getDefaultMessage()));
        return pd;
    }
}
