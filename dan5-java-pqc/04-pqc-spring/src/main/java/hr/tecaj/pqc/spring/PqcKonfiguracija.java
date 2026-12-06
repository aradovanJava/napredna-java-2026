package hr.tecaj.pqc.spring;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;

/**
 * Ključevi su beanovi s imenom (@Qualifier). U produkciji bi se učitavali iz
 * KeyStore-a / HSM-a / Vaulta – ovdje se generiraju pri pokretanju.
 */
@Configuration
@ComponentScan
@PropertySource("classpath:pqc.properties")
public class PqcKonfiguracija {

    @Bean
    public KeyPair potpisniKljucevi(@Value("${pqc.potpis.algoritam}") String algoritam) throws GeneralSecurityException {
        return KeyPairGenerator.getInstance(algoritam).generateKeyPair();
    }

    @Bean
    public KeyPair kemKljucevi(@Value("${pqc.kem.algoritam}") String algoritam) throws GeneralSecurityException {
        return KeyPairGenerator.getInstance(algoritam).generateKeyPair();
    }
}
