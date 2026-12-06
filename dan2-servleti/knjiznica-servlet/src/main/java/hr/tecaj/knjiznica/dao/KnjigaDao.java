package hr.tecaj.knjiznica.dao;

import hr.tecaj.knjiznica.model.Knjiga;

import java.util.List;
import java.util.Optional;

/** Data Access Object – sučelje odvaja poslovnu logiku od načina spremanja podataka. */
public interface KnjigaDao {

    List<Knjiga> dohvatiSve();

    List<Knjiga> trazi(String pojam);

    Optional<Knjiga> dohvati(long id);

    Knjiga spremi(Knjiga knjiga);

    boolean obrisi(long id);
}
