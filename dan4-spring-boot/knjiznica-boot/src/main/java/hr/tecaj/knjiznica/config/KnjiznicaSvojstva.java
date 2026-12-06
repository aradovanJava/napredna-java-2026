package hr.tecaj.knjiznica.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Tipski sigurna konfiguracija: vrijednosti iz application.yml (prefiks "knjiznica")
 * vežu se na record. Mogu se nadjačati varijablama okruženja, npr. KNJIZNICA_NAZIV=...
 */
@ConfigurationProperties(prefix = "knjiznica")
public record KnjiznicaSvojstva(String naziv, String poruka) {
}
