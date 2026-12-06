package hr.tecaj.maven;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TekstUtilTest {

    private final TekstUtil util = new TekstUtil();

    @Test
    void naslovSvakuRijecPocinjeVelikimSlovom() {
        assertEquals("Napredna Java", util.naslov("napredna java"));
    }

    @Test
    void prazanTekstVracaPrazanString() {
        assertEquals("", util.naslov("   "));
    }

    @ParameterizedTest
    @CsvSource({"Ivan Horvat, IH", "ana marija kovač, AMK"})
    void inicijali(String ime, String ocekivano) {
        assertEquals(ocekivano, util.inicijali(ime));
    }
}
