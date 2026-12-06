package hr.tecaj.pqc.bc;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x509.BasicConstraints;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.KeyUsage;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.openssl.jcajce.JcaPEMWriter;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

import java.io.StringWriter;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Security;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * Izrada post-kvantne PKI hijerarhije: CA s ML-DSA-87 potpisuje certifikat poslužitelja s ML-DSA-65 ključem.
 * Rezultat se sprema u PEM datoteke (target/pqc-pki).
 */
public class PqcCertifikatDemo {

    public static void main(String[] args) throws Exception {
        Security.addProvider(new BouncyCastleProvider());

        KeyPair ca = KeyPairGenerator.getInstance("ML-DSA-87", "BC").generateKeyPair();
        X500Name caIme = new X500Name("CN=Tecaj PQC Root CA, O=Napredna Java, C=HR");
        X509Certificate caCert = certifikat(caIme, caIme, ca, ca, "ML-DSA-87", true);

        KeyPair server = KeyPairGenerator.getInstance("ML-DSA-65", "BC").generateKeyPair();
        X509Certificate serverCert = certifikat(new X500Name("CN=localhost, O=Napredna Java, C=HR"),
                caIme, server, ca, "ML-DSA-87", false);

        serverCert.verify(caCert.getPublicKey(), "BC");     // baca iznimku ako potpis nije ispravan
        System.out.println("CA:     " + caCert.getSubjectX500Principal() + " | " + caCert.getSigAlgName());
        System.out.println("Server: " + serverCert.getSubjectX500Principal() + " | ključ " +
                serverCert.getPublicKey().getAlgorithm() + " | potpisao " + serverCert.getIssuerX500Principal());
        System.out.println("Veličina certifikata servera: " + serverCert.getEncoded().length + " B (RSA-2048 ~ 1 kB)");

        Path dir = Files.createDirectories(Path.of("target", "pqc-pki"));
        Files.writeString(dir.resolve("ca.pem"), pem(caCert));
        Files.writeString(dir.resolve("server.pem"), pem(serverCert));
        Files.writeString(dir.resolve("server-kljuc.pem"), pem(server.getPrivate()));
        System.out.println("PEM datoteke spremljene u " + dir.toAbsolutePath());
        System.out.println("Pregled: openssl x509 -in target/pqc-pki/server.pem -text -noout  (OpenSSL 3.5+)");
    }

    static X509Certificate certifikat(X500Name subjekt, X500Name izdavatelj, KeyPair subjektKljucevi,
                                      KeyPair izdavateljKljucevi, String algoritam, boolean jeCa) throws Exception {
        Instant sada = Instant.now();
        JcaX509v3CertificateBuilder b = new JcaX509v3CertificateBuilder(izdavatelj,
                BigInteger.valueOf(sada.toEpochMilli()), Date.from(sada),
                Date.from(sada.plus(365, ChronoUnit.DAYS)), subjekt, subjektKljucevi.getPublic());
        b.addExtension(Extension.basicConstraints, true, new BasicConstraints(jeCa));
        b.addExtension(Extension.keyUsage, true, new KeyUsage(jeCa
                ? KeyUsage.keyCertSign | KeyUsage.cRLSign
                : KeyUsage.digitalSignature));
        ContentSigner potpisivac = new JcaContentSignerBuilder(algoritam).setProvider("BC")
                .build(izdavateljKljucevi.getPrivate());
        X509CertificateHolder holder = b.build(potpisivac);
        return new JcaX509CertificateConverter().setProvider("BC").getCertificate(holder);
    }

    static String pem(Object o) throws Exception {
        StringWriter sw = new StringWriter();
        try (JcaPEMWriter w = new JcaPEMWriter(sw)) {
            w.writeObject(o);
        }
        return sw.toString();
    }
}
