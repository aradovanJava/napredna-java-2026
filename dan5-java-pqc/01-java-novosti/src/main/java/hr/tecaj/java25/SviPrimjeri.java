package hr.tecaj.java25;

/** Pokreće sve primjere redom. Svaki primjer ima i vlastitu main metodu. */
public class SviPrimjeri {

    static void main() throws Exception {
        naslov("Records, sealed i pattern matching (Java 21)");
        PatternMatching.main();
        naslov("Virtualne dretve (Java 21)");
        VirtualneDretve.main();
        naslov("Stream Gatherers (Java 24)");
        StreamGatherers.main();
        naslov("Module import declarations (Java 25)");
        UvozModula.main();
        naslov("Flexible constructor bodies (Java 25)");
        FleksibilniKonstruktori.main();
        naslov("Scoped Values (Java 25)");
        ScopedValues.main();
        naslov("Primitivni tipovi u uzorcima (PREVIEW)");
        pokreniPreview("hr.tecaj.java25.preview.PrimitivniUzorci");
        naslov("Strukturirana konkurentnost (PREVIEW)");
        pokreniPreview("hr.tecaj.java25.preview.StrukturiranaKonkurentnost");
    }

    /**
     * Preview primjeri (src/preview/java) prevode se samo na JDK 25 (profil preview-jdk25),
     * jer preview značajke rade samo kad je release jednak verziji JDK-a. Zato ih pozivamo
     * refleksijom: na novijem JDK-u klasa ne postoji i primjer se preskače.
     */
    private static void pokreniPreview(String klasa) throws Exception {
        try {
            Class.forName(klasa).getMethod("main").invoke(null);
        } catch (ClassNotFoundException e) {
            IO.println("Preskočeno: preview primjeri nisu prevedeni – prevode se samo na JDK 25, profilom preview-jdk25 (trenutno: Java "
                    + Runtime.version().feature() + ").");
        }
    }

    private static void naslov(String t) {
        IO.println("\n=== " + t + " ===");
    }
}
