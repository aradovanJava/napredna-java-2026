package hr.tecaj.pqc;

import javax.crypto.KDF;
import javax.crypto.KEM;
import javax.crypto.KeyAgreement;
import javax.crypto.SecretKey;
import javax.crypto.spec.HKDFParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Arrays;
import java.util.HexFormat;

/**
 * Hibridna razmjena ključeva = klasični ECDH (X25519) + post-kvantni ML-KEM-768.
 * Konačni ključ je siguran dok god JEDAN od dva algoritma nije probijen.
 * Upravo to radi TLS 1.3 grupa X25519MLKEM768 (JEP 527 u Javi 27, Chrome/Firefox/Cloudflare...).
 * Ovdje istu ideju pokazujemo "ručno" pomoću JDK API-ja.
 */
public class HibridniKemDemo {

    public static void main(String[] args) throws Exception {
        // Server ima dva para ključeva: X25519 i ML-KEM-768
        KeyPair serverX = KeyPairGenerator.getInstance("X25519").generateKeyPair();
        KeyPair serverKem = KeyPairGenerator.getInstance("ML-KEM-768").generateKeyPair();

        // --- Klijent ---
        KeyPair klijentX = KeyPairGenerator.getInstance("X25519").generateKeyPair();
        byte[] ecdhKlijent = ecdh(klijentX, serverX);
        KEM.Encapsulated enc = KEM.getInstance("ML-KEM").newEncapsulator(serverKem.getPublic()).encapsulate();
        SecretKey kljucKlijent = kombiniraj(enc.key().getEncoded(), ecdhKlijent);
        // klijent šalje serveru: svoj X25519 javni ključ + ML-KEM šifrat

        // --- Server ---
        byte[] ecdhServer = ecdh(serverX, klijentX);
        SecretKey mlkemServer = KEM.getInstance("ML-KEM").newDecapsulator(serverKem.getPrivate())
                .decapsulate(enc.encapsulation());
        SecretKey kljucServer = kombiniraj(mlkemServer.getEncoded(), ecdhServer);

        System.out.println("X25519 tajna:    " + HexFormat.of().formatHex(ecdhKlijent));
        System.out.println("ML-KEM tajna:    " + HexFormat.of().formatHex(enc.key().getEncoded()));
        System.out.println("Hibridni ključ:  " + HexFormat.of().formatHex(kljucKlijent.getEncoded()));
        System.out.println("Ključevi jednaki: " + Arrays.equals(kljucKlijent.getEncoded(), kljucServer.getEncoded()));
    }

    static byte[] ecdh(KeyPair moj, KeyPair njihov) throws Exception {
        KeyAgreement ka = KeyAgreement.getInstance("X25519");
        ka.init(moj.getPrivate());
        ka.doPhase(njihov.getPublic(), true);
        return ka.generateSecret();
    }

    /** Kao u TLS-u: tajne se spajaju (ML-KEM || X25519) i provlače kroz KDF. */
    static SecretKey kombiniraj(byte[] mlkem, byte[] x25519) throws Exception {
        byte[] spojeno = new byte[mlkem.length + x25519.length];
        System.arraycopy(mlkem, 0, spojeno, 0, mlkem.length);
        System.arraycopy(x25519, 0, spojeno, mlkem.length, x25519.length);
        return KDF.getInstance("HKDF-SHA256").deriveKey("AES", HKDFParameterSpec.ofExtract()
                .addIKM(spojeno)
                .thenExpand("hibridni-kljuc".getBytes(StandardCharsets.UTF_8), 32));
    }
}
