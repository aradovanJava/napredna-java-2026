package hr.tecaj.java25.preview;

/**
 * PREVIEW (JEP 507 u Javi 25, JEP 530 u Javi 26, JEP 532 u Javi 27):
 * primitivni tipovi u uzorcima, instanceof i switch.
 */
public class PrimitivniUzorci {

    static String ocjena(int bodovi) {
        return switch (bodovi) {
            case 100 -> "savršeno";
            case int b when b >= 90 -> "odličan (5)";
            case int b when b >= 75 -> "vrlo dobar (4)";
            case int b when b >= 50 -> "dobar/dovoljan";
            case int _ -> "nedovoljan (1)";
        };
    }

    public static void main() {
        IO.println("95 -> " + ocjena(95) + ", 40 -> " + ocjena(40));
        long velik = 1_000_000_000_000L;
        // instanceof s primitivnim tipom: provjera stane li vrijednost bez gubitka
        if (velik instanceof int i) {
            IO.println("Stane u int: " + i);
        } else {
            IO.println(velik + " NE stane u int bez gubitka podataka");
        }
    }
}
