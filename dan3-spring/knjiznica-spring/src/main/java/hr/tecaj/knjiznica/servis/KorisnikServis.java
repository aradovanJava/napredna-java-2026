package hr.tecaj.knjiznica.servis;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;

/**
 * Pojednostavljena autentikacija korisnika.
 * Lozinke se NE spremaju u čistom obliku – ovdje su SHA-256 sažeci (samo za demo!).
 * U produkciji koristite spori algoritam (bcrypt/argon2) – Spring Security to nudi gotovo.
 */
@org.springframework.stereotype.Service
public class KorisnikServis {

    // admin / admin123   i   polaznik / java2026
    private static final Map<String, String> KORISNICI = Map.of(
            "admin", sazetak("admin123"),
            "polaznik", sazetak("java2026"));

    public boolean provjeri(String korisnickoIme, String lozinka) {
        if (korisnickoIme == null || lozinka == null) {
            return false;
        }
        String ocekivano = KORISNICI.get(korisnickoIme);
        return ocekivano != null && MessageDigest.isEqual(
                ocekivano.getBytes(StandardCharsets.UTF_8), sazetak(lozinka).getBytes(StandardCharsets.UTF_8));
    }

    static String sazetak(String lozinka) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(lozinka.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
