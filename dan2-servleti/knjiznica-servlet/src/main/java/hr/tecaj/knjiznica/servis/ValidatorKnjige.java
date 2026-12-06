package hr.tecaj.knjiznica.servis;

import hr.tecaj.knjiznica.model.Knjiga;

import java.time.Year;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Ručna validacija – vraća mapu "polje -> poruka o grešci".
 * U Springu ćemo ovo zamijeniti anotacijama Bean Validationa (@NotBlank, @Min...).
 */
public class ValidatorKnjige {

    public Map<String, String> validiraj(Knjiga k) {
        Map<String, String> greske = new LinkedHashMap<>();
        if (k.getNaslov() == null || k.getNaslov().isBlank()) {
            greske.put("naslov", "Naslov je obavezan");
        }
        if (k.getAutor() == null || k.getAutor().isBlank()) {
            greske.put("autor", "Autor je obavezan");
        }
        if (k.getGodinaIzdanja() == null) {
            greske.put("godinaIzdanja", "Godina izdanja mora biti broj");
        } else if (k.getGodinaIzdanja() < 1450 || k.getGodinaIzdanja() > Year.now().getValue()) {
            greske.put("godinaIzdanja", "Godina mora biti između 1450 i tekuće godine");
        }
        if (k.getIsbn() != null && !k.getIsbn().isBlank() && !k.getIsbn().matches("\\d{10}|\\d{13}")) {
            greske.put("isbn", "ISBN mora imati 10 ili 13 znamenki");
        }
        return greske;
    }
}
