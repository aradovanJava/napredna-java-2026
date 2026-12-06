package hr.tecaj.knjiznica;

import hr.tecaj.knjiznica.repozitorij.KnjigaRepozitorij;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** "Slice" test – podiže samo JPA sloj (bez weba i sigurnosti). */
@DataJpaTest
class KnjigaRepozitorijTest {

    @Autowired
    private KnjigaRepozitorij repozitorij;

    @Test
    void izvedeniUpit() {
        assertEquals(1, repozitorij
                .findByNaslovContainingIgnoreCaseOrAutorContainingIgnoreCaseOrderByNaslov("šenoa", "šenoa").size());
    }

    @Test
    void jpqlUpit() {
        assertEquals(1, repozitorij.starijeOd(1900).size());
    }
}
