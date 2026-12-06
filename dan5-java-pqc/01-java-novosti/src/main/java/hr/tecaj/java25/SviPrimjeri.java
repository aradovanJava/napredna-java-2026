package hr.tecaj.java25;

import hr.tecaj.java25.preview.PrimitivniUzorci;
import hr.tecaj.java25.preview.StrukturiranaKonkurentnost;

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
        PrimitivniUzorci.main();
        naslov("Strukturirana konkurentnost (PREVIEW)");
        StrukturiranaKonkurentnost.main();
    }

    private static void naslov(String t) {
        IO.println("\n=== " + t + " ===");
    }
}
