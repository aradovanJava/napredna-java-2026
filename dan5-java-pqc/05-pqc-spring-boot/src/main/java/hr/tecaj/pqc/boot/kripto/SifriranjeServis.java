package hr.tecaj.pqc.boot.kripto;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KDF;
import javax.crypto.KEM;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.HKDFParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.PublicKey;
import java.security.SecureRandom;

/**
 * Post-kvantno "hibridno šifriranje" (KEM + DEM):
 * ML-KEM uspostavlja tajnu -> HKDF izvodi AES-256 ključ -> AES-GCM šifrira poruku.
 */
@Service
public class SifriranjeServis {

    /** Paket koji se šalje primatelju. */
    public record SifriranaPoruka(byte[] enkapsulacija, byte[] iv, byte[] sifrat) {}

    private static final byte[] INFO = "pqc-tecaj-aes".getBytes(StandardCharsets.UTF_8);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final KeyPair kljucevi;

    public SifriranjeServis(@Qualifier("kemKljucevi") KeyPair kljucevi) {
        this.kljucevi = kljucevi;
    }

    public PublicKey javniKljuc() {
        return kljucevi.getPublic();
    }

    /** Šifriranje za vlasnika javnog ključa (može se izvesti na klijentu). */
    public static SifriranaPoruka sifriraj(PublicKey primatelj, String tekst) throws GeneralSecurityException {
        KEM.Encapsulated enc = KEM.getInstance("ML-KEM").newEncapsulator(primatelj).encapsulate();
        byte[] iv = new byte[12];
        RANDOM.nextBytes(iv);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, aesKljuc(enc.key()), new GCMParameterSpec(128, iv));
        return new SifriranaPoruka(enc.encapsulation(), iv, c.doFinal(tekst.getBytes(StandardCharsets.UTF_8)));
    }

    /** Dešifriranje privatnim ML-KEM ključem servisa. */
    public String desifriraj(SifriranaPoruka poruka) throws GeneralSecurityException {
        SecretKey tajna = KEM.getInstance("ML-KEM").newDecapsulator(kljucevi.getPrivate()).decapsulate(poruka.enkapsulacija());
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, aesKljuc(tajna), new GCMParameterSpec(128, poruka.iv()));
        return new String(c.doFinal(poruka.sifrat()), StandardCharsets.UTF_8);
    }

    private static SecretKey aesKljuc(SecretKey tajna) throws GeneralSecurityException {
        return KDF.getInstance("HKDF-SHA256").deriveKey("AES",
                HKDFParameterSpec.ofExtract().addIKM(tajna).thenExpand(INFO, 32));
    }
}
