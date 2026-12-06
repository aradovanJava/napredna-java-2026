package hr.tecaj.pqc;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * ML-DSA (FIPS 204, JEP 497): digitalni potpis otporan na kvantna računala.
 * API je identičan klasičnom potpisu (RSA/ECDSA) – mijenja se samo naziv algoritma.
 */
public class MlDsaDemo {

    public static void main(String[] args) throws Exception {
        KeyPair kp = KeyPairGenerator.getInstance("ML-DSA-65").generateKeyPair();
        byte[] dokument = "Ugovor o održavanju tečaja, iznos: 1000 EUR".getBytes(StandardCharsets.UTF_8);

        Signature potpisivac = Signature.getInstance("ML-DSA");
        potpisivac.initSign(kp.getPrivate());
        potpisivac.update(dokument);
        byte[] potpis = potpisivac.sign();

        System.out.printf("Javni ključ: %d B, potpis: %d B (ECDSA P-256: ~91 B, RSA-3072: 384 B)%n",
                kp.getPublic().getEncoded().length, potpis.length);
        System.out.println("Potpis (Base64, početak): " + Base64.getEncoder().encodeToString(potpis).substring(0, 60) + "…");

        // Primatelj dobiva javni ključ u X.509 (SubjectPublicKeyInfo) formatu
        PublicKey javni = KeyFactory.getInstance("ML-DSA")
                .generatePublic(new X509EncodedKeySpec(kp.getPublic().getEncoded()));

        System.out.println("Provjera izvornog dokumenta:    " + provjeri(javni, dokument, potpis));
        byte[] izmijenjen = "Ugovor o održavanju tečaja, iznos: 9000 EUR".getBytes(StandardCharsets.UTF_8);
        System.out.println("Provjera izmijenjenog dokumenta: " + provjeri(javni, izmijenjen, potpis));
    }

    static boolean provjeri(PublicKey kljuc, byte[] podaci, byte[] potpis) throws Exception {
        Signature s = Signature.getInstance("ML-DSA");
        s.initVerify(kljuc);
        s.update(podaci);
        return s.verify(potpis);
    }
}
