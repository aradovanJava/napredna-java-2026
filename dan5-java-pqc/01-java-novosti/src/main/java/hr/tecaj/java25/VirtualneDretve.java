package hr.tecaj.java25;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

/**
 * Virtualne dretve (Java 21): 10 000 "blokirajućih" zadataka bez velikog thread poola.
 * Od Jave 24 (JEP 491) virtualne dretve se više ne "prikvače" (pin) na synchronized blokovima.
 * U Spring Bootu: spring.threads.virtual.enabled=true
 */
public class VirtualneDretve {

    static void main() {
        Instant start = Instant.now();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.range(0, 10_000).forEach(i -> executor.submit(() -> {
                Thread.sleep(Duration.ofMillis(200));   // simulacija I/O operacije
                return i;
            }));
        }   // close() čeka završetak svih zadataka
        IO.println("10 000 zadataka završeno za " + Duration.between(start, Instant.now()).toMillis() + " ms");
    }
}
