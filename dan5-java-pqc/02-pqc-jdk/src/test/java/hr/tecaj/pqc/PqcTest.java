package hr.tecaj.pqc;

import org.junit.jupiter.api.Test;

import javax.crypto.KEM;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;

import static org.junit.jupiter.api.Assertions.*;

class PqcTest {

    @Test
    void mlKemTajneSuJednake() throws Exception {
        KeyPair kp = KeyPairGenerator.getInstance("ML-KEM-768").generateKeyPair();
        KEM kem = KEM.getInstance("ML-KEM");
        KEM.Encapsulated enc = kem.newEncapsulator(kp.getPublic()).encapsulate();
        assertEquals(1088, enc.encapsulation().length);   // veličina šifrata za ML-KEM-768
        assertArrayEquals(enc.key().getEncoded(),
                kem.newDecapsulator(kp.getPrivate()).decapsulate(enc.encapsulation()).getEncoded());
    }

    @Test
    void mlDsaOtkrivaIzmjenu() throws Exception {
        KeyPair kp = KeyPairGenerator.getInstance("ML-DSA-65").generateKeyPair();
        Signature s = Signature.getInstance("ML-DSA");
        s.initSign(kp.getPrivate());
        s.update("izvorno".getBytes());
        byte[] potpis = s.sign();
        assertEquals(3309, potpis.length);                  // veličina ML-DSA-65 potpisa
        assertTrue(MlDsaDemo.provjeri(kp.getPublic(), "izvorno".getBytes(), potpis));
        assertFalse(MlDsaDemo.provjeri(kp.getPublic(), "izmijenjeno".getBytes(), potpis));
    }
}
