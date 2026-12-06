package hr.tecaj.knjiznica.dao;

import org.h2.jdbcx.JdbcConnectionPool;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/** Kreira H2 bazu u memoriji (s connection poolom) i izvodi inicijalne SQL skripte. */
public final class BazaPodataka {

    private BazaPodataka() {
    }

    public static JdbcConnectionPool kreiraj(String naziv) {
        JdbcConnectionPool pool = JdbcConnectionPool.create(
                "jdbc:h2:mem:" + naziv + ";DB_CLOSE_DELAY=-1", "sa", "");
        izvrsiSkriptu(pool, "/schema.sql");
        izvrsiSkriptu(pool, "/data.sql");
        return pool;
    }

    private static void izvrsiSkriptu(DataSource ds, String putanja) {
        try (InputStream in = BazaPodataka.class.getResourceAsStream(putanja);
             Connection c = ds.getConnection();
             Statement st = c.createStatement()) {
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            for (String naredba : sql.split(";")) {
                if (!naredba.isBlank()) {
                    st.execute(naredba);
                }
            }
        } catch (IOException | SQLException e) {
            throw new DaoException("Ne mogu izvršiti skriptu " + putanja, e);
        }
    }
}
