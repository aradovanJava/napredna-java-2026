package hr.tecaj.pqc.bc;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jcajce.SecretKeyWithEncapsulation;
import org.bouncycastle.jcajce.spec.KEMExtractSpec;
import org.bouncycastle.jcajce.spec.KEMGenerateSpec;

import javax.crypto.KeyGenerator;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Security;
import java.security.Signature;
import java.util.Arrays;

/**
 * Bouncy Castle kao JCA provider: isti JCA API, ali dodatni algoritmi
 * (npr. SLH-DSA – FIPS 205, potpis temeljen na hash funkcijama) i podrška za starije JDK-ove (Java 8+).
 */
public class BcAlgoritmiDemo {

    public static void main(String[] args) throws Exception {
        Security.addProvider(new BouncyCastleProvider());
        byte[] poruka = "Poruka za potpis".getBytes(StandardCharsets.UTF_8);

        // ML-DSA (FIPS 204)
        potpis("ML-DSA-65", poruka);
        // SLH-DSA (FIPS 205) – konzervativni izbor: sigurnost počiva samo na hash funkciji
        potpis("SLH-DSA-SHA2-128F", poruka);

        // ML-KEM (FIPS 203) – BC API za enkapsulaciju preko KeyGeneratora
        KeyPair kp = KeyPairGenerator.getInstance("ML-KEM-768", "BC").generateKeyPair();
        KeyGenerator kgEnc = KeyGenerator.getInstance("ML-KEM", "BC");
        kgEnc.init(new KEMGenerateSpec(kp.getPublic(), "AES", 256));
        SecretKeyWithEncapsulation posiljatelj = (SecretKeyWithEncapsulation) kgEnc.generateKey();

        KeyGenerator kgDec = KeyGenerator.getInstance("ML-KEM", "BC");
        kgDec.init(new KEMExtractSpec(kp.getPrivate(), posiljatelj.getEncapsulation(), "AES", 256));
        SecretKeyWithEncapsulation primatelj = (SecretKeyWithEncapsulation) kgDec.generateKey();
        System.out.printf("%-18s šifrat %5d B, ključevi jednaki: %s%n", "ML-KEM-768 (BC)",
                posiljatelj.getEncapsulation().length, Arrays.equals(posiljatelj.getEncoded(), primatelj.getEncoded()));
    }

    static void potpis(String algoritam, byte[] poruka) throws Exception {
        KeyPair kp = KeyPairGenerator.getInstance(algoritam, "BC").generateKeyPair();
        Signature s = Signature.getInstance(algoritam, "BC");
        s.initSign(kp.getPrivate());
        s.update(poruka);
        byte[] potpis = s.sign();
        s.initVerify(kp.getPublic());
        s.update(poruka);
        System.out.printf("%-18s javni ključ %5d B, potpis %6d B, ispravan: %s%n",
                algoritam, kp.getPublic().getEncoded().length, potpis.length, s.verify(potpis));
    }
}
