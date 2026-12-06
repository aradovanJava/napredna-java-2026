package hr.tecaj.knjiznica.servis;

import hr.tecaj.knjiznica.model.Knjiga;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorKnjigeTest {

    private final ValidatorKnjige validator = new ValidatorKnjige();

    @Test
    void ispravnaKnjigaNemaGresaka() {
        assertTrue(validator.validiraj(new Knjiga(null, "Kiklop", "Ranko Marinković", 1965, "9789530612368")).isEmpty());
    }

    @Test
    void prazniPodaciImajuGreske() {
        var greske = validator.validiraj(new Knjiga(null, "", null, 3000, "123"));
        assertEquals(4, greske.size());
        assertTrue(greske.containsKey("naslov"));
        assertTrue(greske.containsKey("isbn"));
    }
}
