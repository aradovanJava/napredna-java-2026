package hr.tecaj.knjiznica.dao;

import hr.tecaj.knjiznica.model.Knjiga;
import org.h2.jdbcx.JdbcConnectionPool;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Integracijski test DAO-a nad pravom (H2) bazom u memoriji. */
class JdbcKnjigaDaoTest {

    private JdbcConnectionPool pool;
    private JdbcKnjigaDao dao;

    @BeforeEach
    void priprema() {
        pool = BazaPodataka.kreiraj("test-" + UUID.randomUUID());
        dao = new JdbcKnjigaDao(pool);
    }

    @AfterEach
    void ciscenje() {
        pool.dispose();
    }

    @Test
    void inicijalniPodaciSuUcitani() {
        assertEquals(6, dao.dohvatiSve().size());
    }

    @Test
    void spremanjeNoveKnjigeDodjeljujeId() {
        Knjiga k = dao.spremi(new Knjiga(null, "Kiklop", "Ranko Marinković", 1965, "9789530612368"));
        assertNotNull(k.getId());
        assertEquals("Kiklop", dao.dohvati(k.getId()).orElseThrow().getNaslov());
    }

    @Test
    void pretragaNeovisnaOVelicinislova() {
        assertEquals(1, dao.trazi("ŠENOA").size());
    }

    @Test
    void brisanje() {
        long id = dao.dohvatiSve().getFirst().getId();
        assertTrue(dao.obrisi(id));
        assertTrue(dao.dohvati(id).isEmpty());
    }
}
