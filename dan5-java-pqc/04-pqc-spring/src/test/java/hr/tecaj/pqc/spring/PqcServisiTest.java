package hr.tecaj.pqc.spring;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(PqcKonfiguracija.class)
class PqcServisiTest {

    @Autowired
    PotpisServis potpis;

    @Autowired
    SifriranjeServis sifriranje;

    @Test
    void potpisIProvjera() throws Exception {
        byte[] p = potpis.potpisi("tekst");
        assertTrue(potpis.provjeri("tekst", p));
        assertFalse(potpis.provjeri("drugi tekst", p));
    }

    @Test
    void sifriranjeIDesifriranje() throws Exception {
        var paket = SifriranjeServis.sifriraj(sifriranje.javniKljuc(), "Pozdrav, ML-KEM!");
        assertEquals("Pozdrav, ML-KEM!", sifriranje.desifriraj(paket));
    }
}
