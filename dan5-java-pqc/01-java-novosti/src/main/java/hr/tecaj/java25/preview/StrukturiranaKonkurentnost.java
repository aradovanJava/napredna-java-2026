package hr.tecaj.java25.preview;

import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Subtask;

/**
 * PREVIEW (JEP 505 u Javi 25; i dalje preview u 26 i 27):
 * podzadaci se tretiraju kao cjelina – ako jedan padne, ostali se otkazuju.
 * Napomena: API se mijenja između verzija – ovaj kod odgovara Javi 25.
 */
public class StrukturiranaKonkurentnost {

    record Narudzba(String korisnik, int brojStavki) {}

    static String dohvatiKorisnika() throws InterruptedException {
        Thread.sleep(100);
        return "Ana Anić";
    }

    static int dohvatiBrojStavki() throws InterruptedException {
        Thread.sleep(150);
        return 3;
    }

    public static void main() throws InterruptedException {
        try (var scope = StructuredTaskScope.open()) {      // zadano: "svi moraju uspjeti"
            Subtask<String> korisnik = scope.fork(StrukturiranaKonkurentnost::dohvatiKorisnika);
            Subtask<Integer> stavke = scope.fork(StrukturiranaKonkurentnost::dohvatiBrojStavki);
            scope.join();                                      // čeka oba podzadatka (u virtualnim dretvama)
            IO.println(new Narudzba(korisnik.get(), stavke.get()));
        }
    }
}
