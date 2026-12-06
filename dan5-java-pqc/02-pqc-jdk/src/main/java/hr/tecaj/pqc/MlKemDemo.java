package hr.tecaj.pqc;

import javax.crypto.Cipher;
import javax.crypto.KDF;
import javax.crypto.KEM;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.HKDFParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Arrays;
import java.util.HexFormat;

/**
 * ML-KEM (FIPS 203, JEP 496): mehanizam enkapsulacije ključa otporan na kvantna računala.
 *
 * Tijek:
 *  1. Primatelj (Bob) generira par ključeva ML-KEM-768 i objavi javni ključ.
 *  2. Pošiljatelj (Alice) "enkapsulira": dobiva zajedničku tajnu + šifrat (encapsulation) koji šalje Bobu.
 *  3. Bob "dekapsulira" šifrat svojim privatnim ključem i dobiva ISTU zajedničku tajnu.
 *  4. Iz tajne se pomoću HKDF-a (KDF API, JEP 510) izvodi AES ključ za simetrično šifriranje poruke.
 */
public class MlKemDemo {

    public static void main(String[] args) throws Exception {
        // 1. Bob: par ključeva (ML-KEM-512 / -768 / -1024 -> sigurnosne razine 1/3/5)
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("ML-KEM-768");
        KeyPair bob = kpg.generateKeyPair();
        System.out.printf("Javni ključ:     %s, %d bajtova%n", bob.getPublic().getAlgorithm(), bob.getPublic().getEncoded().length);
        System.out.printf("Privatni ključ:  %d bajtova%n", bob.getPrivate().getEncoded().length);

        // 2. Alice: enkapsulacija s Bobovim javnim ključem
        KEM kem = KEM.getInstance("ML-KEM");
        KEM.Encapsulated enc = kem.newEncapsulator(bob.getPublic()).encapsulate();
        SecretKey tajnaAlice = enc.key();
        byte[] sifrat = enc.encapsulation();
        System.out.printf("Šifrat (enc.):   %d bajtova%n", sifrat.length);

        // 3. Bob: dekapsulacija
        SecretKey tajnaBob = kem.newDecapsulator(bob.getPrivate()).decapsulate(sifrat);
        System.out.println("Tajne jednake:   " + Arrays.equals(tajnaAlice.getEncoded(), tajnaBob.getEncoded()));
        System.out.println("Zajednička tajna: " + HexFormat.of().formatHex(tajnaAlice.getEncoded()));

        // 4. Izvođenje AES-256 ključa (HKDF) i šifriranje poruke AES-GCM-om
        SecretKey aesAlice = izvediAesKljuc(tajnaAlice);
        byte[] iv = new byte[12];
        SecureRandom.getInstanceStrong().nextBytes(iv);
        byte[] poruka = "Tajna poruka otporna na kvantna računala".getBytes(StandardCharsets.UTF_8);

        Cipher aes = Cipher.getInstance("AES/GCM/NoPadding");
        aes.init(Cipher.ENCRYPT_MODE, aesAlice, new GCMParameterSpec(128, iv));
        byte[] sifrirano = aes.doFinal(poruka);

        aes.init(Cipher.DECRYPT_MODE, izvediAesKljuc(tajnaBob), new GCMParameterSpec(128, iv));
        System.out.println("Dešifrirano:     " + new String(aes.doFinal(sifrirano), StandardCharsets.UTF_8));
    }

    /** KDF API (JEP 510, Java 25): HKDF-Extract + HKDF-Expand. */
    static SecretKey izvediAesKljuc(SecretKey tajna) throws GeneralSecurityException {
        KDF hkdf = KDF.getInstance("HKDF-SHA256");
        return hkdf.deriveKey("AES", HKDFParameterSpec.ofExtract()
                .addIKM(tajna)
                .addSalt("tecaj-napredne-jave".getBytes(StandardCharsets.UTF_8))
                .thenExpand("aes-kljuc".getBytes(StandardCharsets.UTF_8), 32));
    }
}
