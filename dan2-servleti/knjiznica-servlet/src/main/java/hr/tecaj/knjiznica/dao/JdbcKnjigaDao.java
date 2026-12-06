package hr.tecaj.knjiznica.dao;

import hr.tecaj.knjiznica.model.Knjiga;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacija DAO-a "na ruke" pomoću čistog JDBC-a.
 * Uočite koliko je ponavljajućeg koda (otvaranje veze, PreparedStatement,
 * mapiranje ResultSet-a, obrada SQLException-a) – Spring će to riješiti za nas.
 */
public class JdbcKnjigaDao implements KnjigaDao {

    private static final String STUPCI = "id, naslov, autor, godina_izdanja, isbn";

    private final DataSource dataSource;

    public JdbcKnjigaDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Knjiga> dohvatiSve() {
        return upit("SELECT " + STUPCI + " FROM knjiga ORDER BY naslov");
    }

    @Override
    public List<Knjiga> trazi(String pojam) {
        String p = "%" + pojam.toLowerCase() + "%";
        return upit("SELECT " + STUPCI + " FROM knjiga WHERE LOWER(naslov) LIKE ? OR LOWER(autor) LIKE ? ORDER BY naslov", p, p);
    }

    @Override
    public Optional<Knjiga> dohvati(long id) {
        return upit("SELECT " + STUPCI + " FROM knjiga WHERE id = ?", id).stream().findFirst();
    }

    @Override
    public Knjiga spremi(Knjiga k) {
        try (Connection c = dataSource.getConnection()) {
            if (k.getId() == null) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO knjiga (naslov, autor, godina_izdanja, isbn) VALUES (?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    postaviParametre(ps, k);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        k.setId(rs.getLong(1));
                    }
                }
            } else {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE knjiga SET naslov = ?, autor = ?, godina_izdanja = ?, isbn = ? WHERE id = ?")) {
                    postaviParametre(ps, k);
                    ps.setLong(5, k.getId());
                    ps.executeUpdate();
                }
            }
            return k;
        } catch (SQLException e) {
            throw new DaoException("Greška pri spremanju knjige", e);
        }
    }

    @Override
    public boolean obrisi(long id) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM knjiga WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DaoException("Greška pri brisanju knjige", e);
        }
    }

    private void postaviParametre(PreparedStatement ps, Knjiga k) throws SQLException {
        ps.setString(1, k.getNaslov());
        ps.setString(2, k.getAutor());
        ps.setInt(3, k.getGodinaIzdanja());
        ps.setString(4, k.getIsbn());
    }

    private List<Knjiga> upit(String sql, Object... parametri) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parametri.length; i++) {
                ps.setObject(i + 1, parametri[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Knjiga> rezultat = new ArrayList<>();
                while (rs.next()) {
                    rezultat.add(new Knjiga(rs.getLong("id"), rs.getString("naslov"), rs.getString("autor"),
                            rs.getInt("godina_izdanja"), rs.getString("isbn")));
                }
                return rezultat;
            }
        } catch (SQLException e) {
            throw new DaoException("Greška pri izvođenju upita", e);
        }
    }
}
