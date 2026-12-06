package hr.tecaj.pqc.boot.kripto;

import hr.tecaj.pqc.boot.PqcSvojstva;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;

/** Isti beanovi kao u projektu 04-pqc-spring, ali konfiguracija dolazi iz application.yml. */
@Configuration
public class KriptoKonfiguracija {

    @Bean
    public KeyPair potpisniKljucevi(PqcSvojstva svojstva) throws GeneralSecurityException {
        return KeyPairGenerator.getInstance(svojstva.potpisAlgoritam()).generateKeyPair();
    }

    @Bean
    public KeyPair kemKljucevi(PqcSvojstva svojstva) throws GeneralSecurityException {
        return KeyPairGenerator.getInstance(svojstva.kemAlgoritam()).generateKeyPair();
    }
}
