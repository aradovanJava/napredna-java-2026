package hr.tecaj.pqc.boot;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Konfiguracija PQC-a iz application.yml (prefiks "pqc").
 *
 * @param potpisAlgoritam npr. ML-DSA-44 / ML-DSA-65 / ML-DSA-87
 * @param kemAlgoritam    npr. ML-KEM-512 / ML-KEM-768 / ML-KEM-1024
 * @param tlsGrupe        TLS 1.3 grupe za razmjenu ključeva (redoslijed = prioritet), odvojene zarezom;
 *                        prazno = zadane grupe JDK-a (na JDK 27+ to već uključuje X25519MLKEM768)
 */
@ConfigurationProperties(prefix = "pqc")
public record PqcSvojstva(@DefaultValue("ML-DSA-65") String potpisAlgoritam,
                          @DefaultValue("ML-KEM-768") String kemAlgoritam,
                          String tlsGrupe) {
}
