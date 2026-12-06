package hr.tecaj.knjiznica.repozitorij;

import hr.tecaj.knjiznica.model.Knjiga;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Isti DAO kao u Danu 2, ali s JdbcClientom: nema ručnog otvaranja veza,
 * try-with-resources blokova ni hvatanja SQLException-a
 * (Spring ih prevodi u neprovjerene DataAccessException iznimke).
 * @Repository = Spring bean + prevođenje iznimki.
 */
@Repository
public class KnjigaRepozitorij {

    private static final String SELECT = "SELECT id, naslov, autor, godina_izdanja, isbn FROM knjiga ";

    private final JdbcClient jdbc;

    // Konstruktorsko ubacivanje ovisnosti – @Autowired nije potreban kad postoji samo jedan konstruktor
    public KnjigaRepozitorij(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Knjiga> dohvatiSve() {
        return jdbc.sql(SELECT + "ORDER BY naslov").query(Knjiga.class).list();
    }

    public List<Knjiga> trazi(String pojam) {
        return jdbc.sql(SELECT + "WHERE LOWER(naslov) LIKE :p OR LOWER(autor) LIKE :p ORDER BY naslov")
                .param("p", "%" + pojam.toLowerCase() + "%")
                .query(Knjiga.class)
                .list();
    }

    public Optional<Knjiga> dohvati(long id) {
        return jdbc.sql(SELECT + "WHERE id = ?").param(id).query(Knjiga.class).optional();
    }

    public Knjiga spremi(Knjiga k) {
        if (k.getId() == null) {
            KeyHolder kljuc = new GeneratedKeyHolder();
            jdbc.sql("INSERT INTO knjiga (naslov, autor, godina_izdanja, isbn) VALUES (:naslov, :autor, :godinaIzdanja, :isbn)")
                    .paramSource(k)          // parametri se čitaju iz gettera objekta
                    .update(kljuc, "id");
            k.setId(kljuc.getKey().longValue());
        } else {
            jdbc.sql("UPDATE knjiga SET naslov = :naslov, autor = :autor, godina_izdanja = :godinaIzdanja, isbn = :isbn WHERE id = :id")
                    .paramSource(k)
                    .update();
        }
        return k;
    }

    public boolean obrisi(long id) {
        return jdbc.sql("DELETE FROM knjiga WHERE id = ?").param(id).update() == 1;
    }
}
