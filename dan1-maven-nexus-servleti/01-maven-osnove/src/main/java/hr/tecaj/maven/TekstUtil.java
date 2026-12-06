package hr.tecaj.maven;

import org.apache.commons.lang3.StringUtils;

/**
 * Pomoćna klasa koja koristi biblioteku preuzetu iz Maven Central repozitorija.
 */
public class TekstUtil {

    /** Svaku riječ počinje velikim slovom. */
    public String naslov(String tekst) {
        if (StringUtils.isBlank(tekst)) {
            return "";
        }
        String[] rijeci = StringUtils.split(tekst.trim());
        StringBuilder sb = new StringBuilder();
        for (String r : rijeci) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(StringUtils.capitalize(r));
        }
        return sb.toString();
    }

    /** Vraća inicijale, npr. "Ivan Horvat" -> "IH". */
    public String inicijali(String imePrezime) {
        if (StringUtils.isBlank(imePrezime)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String r : StringUtils.split(imePrezime)) {
            sb.append(Character.toUpperCase(r.charAt(0)));
        }
        return sb.toString();
    }
}
