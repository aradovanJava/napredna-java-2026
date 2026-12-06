package hr.tecaj.pqc;

import javax.net.ssl.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.util.Arrays;

/**
 * TLS 1.3 s hibridnom post-kvantnom razmjenom ključeva (JEP 527) – zahtijeva JDK 27+.
 *
 * Od Jave 27 grupa X25519MLKEM768 je PRVA u zadanom popisu, pa je svaka TLS 1.3 veza
 * između dvije Java 27 strane AUTOMATSKI post-kvantno zaštićena – bez promjene koda.
 * Ovdje SERVER namjerno dopušta SAMO hibridne grupe: ako handshake uspije, hibrid je korišten.
 *
 * Detalje handshakea vidite s:  -Djavax.net.debug=ssl:handshake
 */
public class TlsHibridDemo {

    static final String[] HIBRIDNE_GRUPE = {"X25519MLKEM768", "SecP256r1MLKEM768", "SecP384r1MLKEM1024"};
    static final char[] LOZINKA = "tecaj2026".toCharArray();

    public static void main(String[] args) throws Exception {
        int verzija = Runtime.version().feature();
        System.out.println("Java " + Runtime.version());
        if (verzija < 27) {
            System.out.println("Hibridne TLS grupe (JEP 527) dostupne su od JDK 27. Pokrenite primjer s JDK 27+.");
            System.out.println("Na JDK 25 isti scenarij pokazuje projekt 03-pqc-bouncycastle (BCJSSE).");
            return;
        }
        SSLContext ctx = kontekst(generirajKeystore());

        try (SSLServerSocket server = (SSLServerSocket) ctx.getServerSocketFactory().createServerSocket(0)) {
            SSLParameters sp = server.getSSLParameters();
            sp.setProtocols(new String[]{"TLSv1.3"});
            sp.setNamedGroups(HIBRIDNE_GRUPE);           // server prihvaća SAMO hibridne grupe
            server.setSSLParameters(sp);

            Thread.ofVirtual().start(() -> posluzi(server));

            try (SSLSocket klijent = (SSLSocket) ctx.getSocketFactory().createSocket("localhost", server.getLocalPort())) {
                // klijent koristi ZADANE postavke JDK 27 (X25519MLKEM768 je prvi u popisu)
                System.out.println("Zadane grupe klijenta: " + Arrays.toString(klijent.getSSLParameters().getNamedGroups()));
                klijent.startHandshake();
                System.out.println("Protokol: " + klijent.getSession().getProtocol() + ", šifra: " + klijent.getSession().getCipherSuite());
                var in = new BufferedReader(new InputStreamReader(klijent.getInputStream(), StandardCharsets.UTF_8));
                System.out.println("Odgovor servera: " + in.readLine());
                System.out.println("Handshake uspio uz isključivo hibridne grupe -> veza je post-kvantno zaštićena.");
            }
        }
    }

    static void posluzi(SSLServerSocket server) {
        try (SSLSocket s = (SSLSocket) server.accept();
             var out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {
            out.println("Pozdrav preko TLS 1.3 + X25519MLKEM768!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Za demo generiramo keystore (EC certifikat za localhost) alatom keytool iz istog JDK-a. */
    static Path generirajKeystore() throws Exception {
        Path ks = Files.createTempDirectory("tls-demo").resolve("server.p12");
        Path keytool = Path.of(System.getProperty("java.home"), "bin", "keytool");
        Process p = new ProcessBuilder(keytool.toString(), "-genkeypair", "-alias", "server",
                "-keyalg", "EC", "-groupname", "secp256r1", "-dname", "CN=localhost", "-validity", "1",
                "-ext", "SAN=dns:localhost", "-keystore", ks.toString(), "-storetype", "PKCS12",
                "-storepass", new String(LOZINKA)).inheritIO().start();
        if (p.waitFor() != 0) {
            throw new IllegalStateException("keytool nije uspio");
        }
        return ks;
    }

    static SSLContext kontekst(Path keystore) throws Exception {
        KeyStore ks = KeyStore.getInstance("PKCS12");
        try (InputStream in = Files.newInputStream(keystore)) {
            ks.load(in, LOZINKA);
        }
        KeyManagerFactory kmf = KeyManagerFactory.getInstance("PKIX");
        kmf.init(ks, LOZINKA);
        TrustManagerFactory tmf = TrustManagerFactory.getInstance("PKIX");
        tmf.init(ks);    // klijent vjeruje samopotpisanom certifikatu (samo za demo!)
        SSLContext ctx = SSLContext.getInstance("TLSv1.3");
        ctx.init(kmf.getKeyManagers(), tmf.getTrustManagers(), null);
        return ctx;
    }
}
