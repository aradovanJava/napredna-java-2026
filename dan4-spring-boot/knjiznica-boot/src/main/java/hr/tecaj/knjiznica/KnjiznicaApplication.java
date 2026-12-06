package hr.tecaj.knjiznica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Ulazna točka aplikacije. @SpringBootApplication =
 *   @SpringBootConfiguration + @EnableAutoConfiguration + @ComponentScan.
 * Nema web.xml-a, WebAppInitializer-a, RootConfig/WebConfig klasa ni vanjskog servlet kontejnera:
 * ugrađeni Tomcat se pokreće iz main metode.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class KnjiznicaApplication {

    public static void main(String[] args) {
        SpringApplication.run(KnjiznicaApplication.class, args);
    }
}
