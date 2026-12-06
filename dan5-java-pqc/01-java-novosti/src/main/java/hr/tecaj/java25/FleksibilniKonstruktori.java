package hr.tecaj.java25;

/**
 * JEP 513 (Java 25): naredbe PRIJE poziva super(...)/this(...).
 * Validacija argumenata prije nego što se pozove (možda skup) konstruktor nadklase.
 */
public class FleksibilniKonstruktori {

    static class Osoba {
        final String ime;
        Osoba(String ime) {
            this.ime = ime;
        }
    }

    static class Zaposlenik extends Osoba {
        final String oib;

        Zaposlenik(String ime, String oib) {
            if (oib == null || !oib.matches("\\d{11}")) {          // prije Jave 25: compile error
                throw new IllegalArgumentException("OIB mora imati 11 znamenki");
            }
            this.oib = oib;   // polja se smiju inicijalizirati prije super()
            super(ime.trim());
        }
    }

    static void main() {
        IO.println("Kreiran: " + new Zaposlenik("  Ana ", "12345678901").ime);
        try {
            new Zaposlenik("Ivo", "123");
        } catch (IllegalArgumentException e) {
            IO.println("Očekivana greška: " + e.getMessage());
        }
    }
}
