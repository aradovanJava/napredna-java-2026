package hr.tecaj.pqc.boot.kripto;

import hr.tecaj.pqc.boot.PqcSvojstva;
import org.apache.tomcat.util.net.SSLHostConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.tomcat.TomcatConnectorCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Odabir TLS grupa (key exchange) za ugrađeni Tomcat.
 *
 * Spring Boot 4.2 SSL bundle (spring.ssl.bundle.*.options) zasad nudi samo "ciphers" i
 * "enabled-protocols" – podrška za "named groups" prati se u spring-boot issue #46968.
 * Do tada grupe postavljamo izravno na Tomcatov SSLHostConfig (Tomcat 11.0.13+),
 * ili globalno za cijeli JVM:  -Djdk.tls.namedGroups=X25519MLKEM768,x25519
 */
@Configuration
@ConditionalOnProperty(prefix = "pqc", name = "tls-grupe")
public class TlsGrupeKonfiguracija {

    private static final Logger log = LoggerFactory.getLogger(TlsGrupeKonfiguracija.class);

    @Bean
    public TomcatConnectorCustomizer tlsGrupe(PqcSvojstva svojstva) {
        return connector -> {
            for (SSLHostConfig ssl : connector.findSslHostConfigs()) {
                ssl.setGroups(svojstva.tlsGrupe());
                log.info("TLS grupe za {}: {}", ssl.getHostName(), svojstva.tlsGrupe());
            }
        };
    }
}
