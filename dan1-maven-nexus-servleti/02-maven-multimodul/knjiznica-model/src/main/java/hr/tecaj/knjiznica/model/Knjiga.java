package hr.tecaj.knjiznica.model;

import java.util.Objects;

/**
 * Domenski model knjige – koristi se kroz cijeli tečaj.
 * Record automatski generira konstruktor, gettere, equals, hashCode i toString.
 */
public record Knjiga(Long id, String naslov, String autor, int godinaIzdanja, String isbn) {

    public Knjiga {
        Objects.requireNonNull(naslov, "Naslov je obavezan");
        Objects.requireNonNull(autor, "Autor je obavezan");
        if (godinaIzdanja < 1450) {
            throw new IllegalArgumentException("Godina izdanja nije ispravna: " + godinaIzdanja);
        }
    }
}
