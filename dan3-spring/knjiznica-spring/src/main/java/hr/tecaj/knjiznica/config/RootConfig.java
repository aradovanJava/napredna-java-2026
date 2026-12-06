package hr.tecaj.knjiznica.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import javax.sql.DataSource;

/**
 * Java konfiguracija Spring IoC kontejnera.
 * Sve što smo u servlet verziji radili ručno u ServletContextListeneru
 * (kreiranje baze, DAO-a, servisa i njihovo povezivanje) ovdje deklarativno opisujemo,
 * a Spring kreira objekte (beanove) i ubacuje ovisnosti (Dependency Injection).
 */
@Configuration
@ComponentScan(basePackages = {"hr.tecaj.knjiznica.repozitorij", "hr.tecaj.knjiznica.servis"})
@EnableTransactionManagement
@PropertySource(value = "classpath:aplikacija.properties", encoding = "UTF-8")
public class RootConfig {

    /** Ugrađena H2 baza – Spring sam izvodi schema.sql i data.sql. */
    @Bean(destroyMethod = "shutdown")
    public DataSource dataSource() {
        return new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .setName("knjiznica")
                .generateUniqueName(true)
                .addScripts("classpath:schema.sql", "classpath:data.sql")
                .setScriptEncoding("UTF-8")
                .build();
    }

    /** Moderni, "fluent" API za JDBC – zamjenjuje sav ponavljajući JDBC kod. */
    @Bean
    public JdbcClient jdbcClient(DataSource dataSource) {
        return JdbcClient.create(dataSource);
    }

    /** Omogućuje @Transactional nad metodama servisa. */
    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    /** Poruke (i18n) – npr. prijevod poruke o pogrešnom tipu podatka u formi. */
    @Bean
    public MessageSource messageSource() {
        ResourceBundleMessageSource ms = new ResourceBundleMessageSource();
        ms.setBasename("messages");
        ms.setDefaultEncoding("UTF-8");
        return ms;
    }

    /** Bean Validation (Hibernate Validator) integriran u Spring. */
    @Bean
    public LocalValidatorFactoryBean validator(MessageSource messageSource) {
        LocalValidatorFactoryBean v = new LocalValidatorFactoryBean();
        v.setValidationMessageSource(messageSource);
        return v;
    }
}
