package hr.tecaj.pqc.spring;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.Base64;

/** Pokretanje Spring konteksta bez Spring Boota i korištenje PQC servisa. */
public class PqcSpringAplikacija {

    public static void main(String[] args) throws Exception {
        try (var ctx = new AnnotationConfigApplicationContext(PqcKonfiguracija.class)) {
            PotpisServis potpis = ctx.getBean(PotpisServis.class);
            SifriranjeServis sifriranje = ctx.getBean(SifriranjeServis.class);

            String dokument = "Račun br. 2026-001, iznos 1.250,00 EUR";
            byte[] p = potpis.potpisi(dokument);
            System.out.println("Algoritam potpisa: " + potpis.javniKljuc().getAlgorithm() + ", duljina potpisa: " + p.length + " B");
            System.out.println("Potpis ispravan:   " + potpis.provjeri(dokument, p));

            var paket = SifriranjeServis.sifriraj(sifriranje.javniKljuc(), "Tajni podaci o plaćama");
            System.out.println("Šifrat (Base64):   " + Base64.getEncoder().encodeToString(paket.sifrat()));
            System.out.println("Dešifrirano:       " + sifriranje.desifriraj(paket));
        }
    }
}
