package hr.tecaj.pqc.boot.klijent;

import hr.tecaj.pqc.boot.kripto.PotpisServis;
import hr.tecaj.pqc.boot.kripto.SifriranjeServis;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.TrustManagerFactory;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Map;

/**
 * Samostalni klijent (pokrenite DOK server radi):
 *  1. preko HTTPS-a dohvaća javne ključeve servera,
 *  2. ML-KEM-om šifrira poruku koju samo server može dešifrirati,
 *  3. traži da server potpiše tekst ML-DSA-om i LOKALNO provjerava potpis.
 * Na JDK 27+ sam HTTPS kanal koristi hibridnu razmjenu ključeva X25519MLKEM768.
 */
public class PqcKlijent {

    static final String URL = "https://localhost:8443/api/pqc";
    static final JsonMapper JSON = JsonMapper.builder().build();

    public static void main(String[] args) throws Exception {
        HttpClient http = HttpClient.newBuilder().sslContext(sslContext()).sslParameters(tlsParametri()).build();

        JsonNode kljucevi = get(http, "/javni-kljucevi");
        PublicKey kemKljuc = javniKljuc(kljucevi.get("kemAlgoritam").asString(), kljucevi.get("kemJavniKljuc").asString());
        PublicKey potpisKljuc = javniKljuc("ML-DSA", kljucevi.get("potpisJavniKljuc").asString());
        System.out.println("Dohvaćeni ključevi: " + kemKljuc.getAlgorithm() + " i " + potpisKljuc.getAlgorithm());

        // 2. ML-KEM šifriranje na klijentu
        var paket = SifriranjeServis.sifriraj(kemKljuc, "Tajna poruka klijenta: PIN 4321");
        Base64.Encoder b64 = Base64.getEncoder();
        JsonNode odgovor = post(http, "/desifriraj", Map.of(
                "enkapsulacija", b64.encodeToString(paket.enkapsulacija()),
                "iv", b64.encodeToString(paket.iv()),
                "sifrat", b64.encodeToString(paket.sifrat())));
        System.out.println("Server je dešifrirao: " + odgovor.get("tekst").asString());

        // 3. ML-DSA potpis na serveru, provjera na klijentu
        JsonNode potpis = post(http, "/potpisi", Map.of("tekst", "Potvrda narudžbe 2026-42"));
        boolean ispravan = PotpisServis.provjeri(potpisKljuc, potpis.get("tekst").asString(),
                Base64.getDecoder().decode(potpis.get("potpis").asString()));
        System.out.println("Potpis servera (" + potpis.get("algoritam").asString() + ") ispravan: " + ispravan);

        System.out.println("TLS info: " + get(http, "/info"));
    }

    static PublicKey javniKljuc(String algoritam, String base64) throws Exception {
        String obitelj = algoritam.startsWith("ML-KEM") ? "ML-KEM" : "ML-DSA";
        return KeyFactory.getInstance(obitelj).generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(base64)));
    }

    static JsonNode get(HttpClient http, String put) throws Exception {
        var r = http.send(HttpRequest.newBuilder(URI.create(URL + put)).GET().build(), HttpResponse.BodyHandlers.ofString());
        return JSON.readTree(r.body());
    }

    static JsonNode post(HttpClient http, String put, Object tijelo) throws Exception {
        var r = http.send(HttpRequest.newBuilder(URI.create(URL + put))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(tijelo))).build(),
                HttpResponse.BodyHandlers.ofString());
        return JSON.readTree(r.body());
    }

    /** Klijent vjeruje razvojnom certifikatu servera (tls/server.p12) – samo za demo! */
    static SSLContext sslContext() throws Exception {
        KeyStore ts = KeyStore.getInstance("PKCS12");
        try (InputStream in = PqcKlijent.class.getResourceAsStream("/tls/server.p12")) {
            ts.load(in, "tecaj2026".toCharArray());
        }
        TrustManagerFactory tmf = TrustManagerFactory.getInstance("PKIX");
        tmf.init(ts);
        SSLContext ctx = SSLContext.getInstance("TLSv1.3");
        ctx.init(null, tmf.getTrustManagers(), null);
        return ctx;
    }

    /** Na JDK 27+ eksplicitno tražimo hibridnu grupu; na starijim JDK-ovima ostavljamo zadane. */
    static SSLParameters tlsParametri() {
        SSLParameters p = new SSLParameters();
        p.setProtocols(new String[]{"TLSv1.3"});
        if (Runtime.version().feature() >= 27) {
            p.setNamedGroups(new String[]{"X25519MLKEM768", "x25519"});
        }
        return p;
    }
}
