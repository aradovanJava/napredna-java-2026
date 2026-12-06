package hr.tecaj.knjiznica.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KatalogTest {

    @Test
    void trazenjePoAutoru() {
        Katalog katalog = new Katalog();
        katalog.dodaj("Povratak Filipa Latinovicza", "Miroslav Krleža", 1932, "978-953-0-1");
        katalog.dodaj("Zlato i srebro Zadra", "Marija Jurić Zagorka", 1913, "978-953-0-2");
        assertEquals(1, katalog.trazi("krleža").size());
        assertEquals(2, katalog.velicina());
    }

    @Test
    void neispravnaGodinaBacaIznimku() {
        assertThrows(IllegalArgumentException.class,
                () -> new Knjiga(1L, "Naslov", "Autor", 1000, "x"));
    }
}
