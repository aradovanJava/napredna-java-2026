package hr.tecaj.pqc.boot.web;

import hr.tecaj.pqc.boot.PqcSvojstva;
import hr.tecaj.pqc.boot.kripto.PotpisServis;
import hr.tecaj.pqc.boot.kripto.SifriranjeServis;
import hr.tecaj.pqc.boot.kripto.SifriranjeServis.SifriranaPoruka;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST API za post-kvantne operacije. Binarni podaci se prenose kao Base64.
 */
@RestController
@RequestMapping("/api/pqc")
public class PqcController {

    public record ZahtjevPotpisa(String tekst) {}
    public record Potpis(String tekst, String potpis, String algoritam) {}
    public record RezultatProvjere(boolean ispravan) {}
    public record JavniKljucevi(String potpisAlgoritam, String potpisJavniKljuc, String kemAlgoritam, String kemJavniKljuc) {}
    public record SifriraniZahtjev(String enkapsulacija, String iv, String sifrat) {}
    public record Desifrirano(String tekst) {}

    private static final Base64.Encoder B64 = Base64.getEncoder();
    private static final Base64.Decoder D64 = Base64.getDecoder();

    private final PotpisServis potpisServis;
    private final SifriranjeServis sifriranjeServis;
    private final PqcSvojstva svojstva;

    public PqcController(PotpisServis potpisServis, SifriranjeServis sifriranjeServis, PqcSvojstva svojstva) {
        this.potpisServis = potpisServis;
        this.sifriranjeServis = sifriranjeServis;
        this.svojstva = svojstva;
    }

    /** Podaci o TLS vezi i JVM-u. */
    @GetMapping("/info")
    public Map<String, Object> info(HttpServletRequest req) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("java", Runtime.version().toString());
        m.put("https", req.isSecure());
        m.put("tlsSifra", req.getAttribute("jakarta.servlet.request.cipher_suite"));
        m.put("tlsProtokol", req.getAttribute("org.apache.tomcat.util.net.secure_protocol_version"));
        m.put("konfiguriraneTlsGrupe", svojstva.tlsGrupe() == null ? "zadane grupe JDK-a" : svojstva.tlsGrupe());
        m.put("jdk.tls.namedGroups", System.getProperty("jdk.tls.namedGroups", "(nije postavljeno)"));
        m.put("napomena", Runtime.version().feature() >= 27
                ? "JDK 27+: X25519MLKEM768 je zadana prva grupa – TLS 1.3 veze su hibridno post-kvantne"
                : "JDK < 27: JSSE ne podržava hibridne TLS grupe – koristite JDK 27+ ili Bouncy Castle (BCJSSE)");
        return m;
    }

    @GetMapping("/javni-kljucevi")
    public JavniKljucevi javniKljucevi() {
        return new JavniKljucevi(svojstva.potpisAlgoritam(), B64.encodeToString(potpisServis.javniKljuc().getEncoded()),
                svojstva.kemAlgoritam(), B64.encodeToString(sifriranjeServis.javniKljuc().getEncoded()));
    }

    @PostMapping("/potpisi")
    public Potpis potpisi(@RequestBody ZahtjevPotpisa zahtjev) throws GeneralSecurityException {
        return new Potpis(zahtjev.tekst(), B64.encodeToString(potpisServis.potpisi(zahtjev.tekst())), svojstva.potpisAlgoritam());
    }

    @PostMapping("/provjeri")
    public RezultatProvjere provjeri(@RequestBody Potpis potpis) throws GeneralSecurityException {
        return new RezultatProvjere(potpisServis.provjeri(potpis.tekst(), D64.decode(potpis.potpis())));
    }

    @PostMapping("/desifriraj")
    public Desifrirano desifriraj(@RequestBody SifriraniZahtjev z) throws GeneralSecurityException {
        return new Desifrirano(sifriranjeServis.desifriraj(new SifriranaPoruka(
                D64.decode(z.enkapsulacija()), D64.decode(z.iv()), D64.decode(z.sifrat()))));
    }
}
