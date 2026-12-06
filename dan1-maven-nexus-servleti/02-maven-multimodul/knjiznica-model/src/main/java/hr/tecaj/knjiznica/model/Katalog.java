package hr.tecaj.knjiznica.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/** Jednostavan katalog knjiga u memoriji. */
public class Katalog {

    private final List<Knjiga> knjige = new ArrayList<>();
    private final AtomicLong brojac = new AtomicLong();

    public Knjiga dodaj(String naslov, String autor, int godina, String isbn) {
        Knjiga k = new Knjiga(brojac.incrementAndGet(), naslov, autor, godina, isbn);
        knjige.add(k);
        return k;
    }

    public List<Knjiga> trazi(String pojam) {
        String p = pojam == null ? "" : pojam.toLowerCase();
        return knjige.stream()
                .filter(k -> k.naslov().toLowerCase().contains(p) || k.autor().toLowerCase().contains(p))
                .sorted(Comparator.comparing(Knjiga::naslov))
                .toList();
    }

    public int velicina() {
        return knjige.size();
    }
}
