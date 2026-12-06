package hr.tecaj.pqc.bc;

import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jsse.provider.BouncyCastleJsseProvider;

import javax.net.ssl.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.Security;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.security.spec.ECGenParameterSpec;

/**
 * Hibridni post-kvantni TLS 1.3 (X25519MLKEM768) pomoću BCJSSE providera – radi već na Javi 25
 * (pa i na starijim verzijama). Server i klijent dopuštaju SAMO hibridnu grupu, pa uspješan
 * handshake dokazuje da je razmjena ključeva post-kvantna.
 *
 * Grupe se zadaju standardnim svojstvom jdk.tls.namedGroups koje BCJSSE poštuje.
 */
public class HibridniTlsBcDemo {

    static final char[] LOZINKA = "tecaj2026".toCharArray();

    public static void main(String[] args) throws Exception {
        // BCJSSE inače ispisuje puno INFO poruka u konzolu
        java.util.logging.Logger.getLogger("org.bouncycastle.jsse").setLevel(java.util.logging.Level.SEVERE);
        // Dopuštamo SAMO hibridnu grupu (može se nadjačati s -Djdk.tls.namedGroups=...)
        if (System.getProperty("jdk.tls.namedGroups") == null) {
            System.setProperty("jdk.tls.namedGroups", "X25519MLKEM768");
        }
        Security.insertProviderAt(new BouncyCastleProvider(), 1);
        Security.insertProviderAt(new BouncyCastleJsseProvider(), 2);

        SSLContext ctx = kontekst();
        try (SSLServerSocket server = (SSLServerSocket) ctx.getServerSocketFactory().createServerSocket(0)) {
            server.setEnabledProtocols(new String[]{"TLSv1.3"});
            Thread.ofVirtual().start(() -> posluzi(server));

            try (SSLSocket klijent = (SSLSocket) ctx.getSocketFactory().createSocket("localhost", server.getLocalPort())) {
                klijent.setEnabledProtocols(new String[]{"TLSv1.3"});
                klijent.startHandshake();
                SSLSession s = klijent.getSession();
                System.out.println("Provider:   " + ctx.getProvider().getName());
                System.out.println("Protokol:   " + s.getProtocol());
                System.out.println("Šifra:      " + s.getCipherSuite());
                System.out.println("Dopuštene grupe: " + System.getProperty("jdk.tls.namedGroups"));
                var in = new BufferedReader(new InputStreamReader(klijent.getInputStream(), StandardCharsets.UTF_8));
                System.out.println("Server kaže: " + in.readLine());
            }
        }
    }

    static void posluzi(SSLServerSocket server) {
        try (SSLSocket s = (SSLSocket) server.accept();
             var out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {
            out.println("Pozdrav preko hibridnog post-kvantnog TLS-a!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Samopotpisani ECDSA certifikat (autentikacija) + hibridna razmjena ključeva (povjerljivost). */
    static SSLContext kontekst() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("EC", "BC");
        kpg.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair kp = kpg.generateKeyPair();
        X500Name ime = new X500Name("CN=localhost");
        X509Certificate cert = PqcCertifikatDemo.certifikat(ime, ime, kp, kp, "SHA256withECDSA", false);

        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(null, null);
        ks.setKeyEntry("server", kp.getPrivate(), LOZINKA, new Certificate[]{cert});
        KeyStore ts = KeyStore.getInstance("PKCS12");
        ts.load(null, null);
        ts.setCertificateEntry("server", cert);

        KeyManagerFactory kmf = KeyManagerFactory.getInstance("PKIX", "BCJSSE");
        kmf.init(ks, LOZINKA);
        TrustManagerFactory tmf = TrustManagerFactory.getInstance("PKIX", "BCJSSE");
        tmf.init(ts);
        SSLContext ctx = SSLContext.getInstance("TLSv1.3", "BCJSSE");
        ctx.init(kmf.getKeyManagers(), tmf.getTrustManagers(), null);
        return ctx;
    }
}
