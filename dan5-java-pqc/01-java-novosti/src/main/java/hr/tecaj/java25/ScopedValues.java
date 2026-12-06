package hr.tecaj.java25;

/**
 * Scoped Values (JEP 506, Java 25 finalno) – nepromjenjiva, sigurnija i brža
 * zamjena za ThreadLocal, idealna uz virtualne dretve.
 */
public class ScopedValues {

    private static final ScopedValue<String> KORISNIK = ScopedValue.newInstance();

    static void main() {
        ScopedValue.where(KORISNIK, "ana").run(ScopedValues::obradiZahtjev);
        IO.println("Izvan opsega, vezan? " + KORISNIK.isBound());
    }

    static void obradiZahtjev() {
        // vrijednost je dostupna duboko u lancu poziva bez prosljeđivanja parametra
        IO.println("Obrađujem zahtjev za korisnika: " + KORISNIK.get());
        ScopedValue.where(KORISNIK, "admin").run(() ->
                IO.println("Ugniježđeni opseg (rebinding): " + KORISNIK.get()));
        IO.println("Natrag u vanjskom opsegu: " + KORISNIK.get());
    }
}
