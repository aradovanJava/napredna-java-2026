package hr.tecaj.java25;

import module java.base;   // JEP 511 (Java 25): uvozi sve javne pakete modula java.base

/** Jedna import naredba umjesto java.util.*, java.util.stream.*, java.time.* ... */
public class UvozModula {

    static void main() {
        Map<String, List<String>> poSlovu = Stream.of("Zagreb", "Split", "Rijeka", "Zadar", "Sisak")
                .collect(Collectors.groupingBy(g -> g.substring(0, 1), TreeMap::new, Collectors.toList()));
        IO.println(poSlovu + " @ " + LocalDate.now());
    }
}
