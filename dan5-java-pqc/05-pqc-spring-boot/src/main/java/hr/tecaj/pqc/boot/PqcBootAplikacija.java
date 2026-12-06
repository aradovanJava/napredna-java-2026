package hr.tecaj.pqc.boot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class PqcBootAplikacija {

    public static void main(String[] args) {
        SpringApplication.run(PqcBootAplikacija.class, args);
    }
}
