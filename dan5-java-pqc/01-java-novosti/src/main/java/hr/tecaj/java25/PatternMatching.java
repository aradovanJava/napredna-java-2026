package hr.tecaj.java25;

/**
 * Podsjetnik (Java 21 LTS): record + sealed + switch s uzorcima (record patterns).
 * Kompajler zna sve podtipove sealed sučelja -> switch ne treba "default".
 */
public class PatternMatching {

    sealed interface Oblik permits Krug, Pravokutnik, Trokut {}
    record Krug(double r) implements Oblik {}
    record Pravokutnik(double a, double b) implements Oblik {}
    record Trokut(double a, double v) implements Oblik {}

    static double povrsina(Oblik o) {
        return switch (o) {
            case Krug(double r) -> Math.PI * r * r;
            case Pravokutnik(double a, double b) when a == b -> a * a;   // guard
            case Pravokutnik(double a, double b) -> a * b;
            case Trokut(double a, double v) -> a * v / 2;
        };
    }

    static void main() {
        for (Oblik o : new Oblik[]{new Krug(1), new Pravokutnik(2, 3), new Pravokutnik(4, 4), new Trokut(3, 4)}) {
            IO.println(o + " -> površina = " + String.format("%.2f", povrsina(o)));
        }
        // Unnamed variables "_" (Java 22)
        Object x = new Pravokutnik(5, 6);
        if (x instanceof Pravokutnik(var a, _)) {
            IO.println("Širina pravokutnika: " + a);
        }
    }
}
