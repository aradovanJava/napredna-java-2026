package hr.tecaj.pqc;

import java.security.Provider;
import java.security.Security;

/** Ispisuje PQC algoritme koje nudi instalirani JDK. */
public class PodrzaniAlgoritmi {

    public static void main(String[] args) {
        System.out.println("Java " + Runtime.version());
        for (Provider p : Security.getProviders()) {
            p.getServices().stream()
                    .filter(s -> s.getAlgorithm().startsWith("ML-") || s.getAlgorithm().startsWith("HKDF")
                            || s.getAlgorithm().startsWith("SLH") || s.getAlgorithm().contains("MLKEM"))
                    .forEach(s -> System.out.printf("%-10s %-20s %s%n", p.getName(), s.getType(), s.getAlgorithm()));
        }
    }
}
