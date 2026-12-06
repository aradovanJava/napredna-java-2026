package hr.tecaj.pqc.boot.kripto;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.PublicKey;
import java.security.Signature;

/** ML-DSA potpisivanje i provjera potpisa. */
@Service
public class PotpisServis {

    private final KeyPair kljucevi;

    public PotpisServis(@Qualifier("potpisniKljucevi") KeyPair kljucevi) {
        this.kljucevi = kljucevi;
    }

    public byte[] potpisi(String tekst) throws GeneralSecurityException {
        Signature s = Signature.getInstance("ML-DSA");
        s.initSign(kljucevi.getPrivate());
        s.update(tekst.getBytes(StandardCharsets.UTF_8));
        return s.sign();
    }

    public boolean provjeri(String tekst, byte[] potpis) throws GeneralSecurityException {
        return provjeri(kljucevi.getPublic(), tekst, potpis);
    }

    public static boolean provjeri(PublicKey kljuc, String tekst, byte[] potpis) throws GeneralSecurityException {
        Signature s = Signature.getInstance("ML-DSA");
        s.initVerify(kljuc);
        s.update(tekst.getBytes(StandardCharsets.UTF_8));
        return s.verify(potpis);
    }

    public PublicKey javniKljuc() {
        return kljucevi.getPublic();
    }
}
