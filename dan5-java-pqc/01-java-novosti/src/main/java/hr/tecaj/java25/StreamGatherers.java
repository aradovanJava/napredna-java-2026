package hr.tecaj.java25;

import java.util.List;
import java.util.stream.Gatherers;
import java.util.stream.Stream;

/** Stream Gatherers (JEP 485, Java 24) – vlastite međuoperacije nad tokovima. */
public class StreamGatherers {

    static void main() {
        List<Integer> brojevi = List.of(1, 2, 3, 4, 5, 6, 7, 8);

        // Grupe fiksne veličine
        IO.println("windowFixed(3):   " + brojevi.stream().gather(Gatherers.windowFixed(3)).toList());
        // Klizni prozor
        IO.println("windowSliding(3): " + brojevi.stream().gather(Gatherers.windowSliding(3)).toList());
        // Kumulativni zbroj
        IO.println("scan (+):         " + brojevi.stream().gather(Gatherers.scan(() -> 0, Integer::sum)).toList());
        // Paralelno mapiranje s ograničenom konkurentnošću (koristi virtualne dretve)
        IO.println("mapConcurrent:    " + Stream.of("ana", "ivo", "marko")
                .gather(Gatherers.mapConcurrent(2, String::toUpperCase)).toList());
    }
}
