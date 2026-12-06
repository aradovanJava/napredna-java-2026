# Dan 4 – „Knjižnica” u Spring Bootu

```bash
cd knjiznica-boot
mvn spring-boot:run                                  # ili Run na KnjiznicaApplication
mvn spring-boot:run -Dspring-boot.run.profiles=prod  # profil "prod"
mvn test
mvn package && java -jar target/knjiznica-boot-1.0.0-SNAPSHOT.jar
mvn spring-boot:build-image                          # OCI/Docker slika (potreban Docker)
```

* Aplikacija: http://localhost:8080 · H2 konzola: http://localhost:8080/h2-console (`jdbc:h2:mem:knjiznica`, korisnik `sa`)
* Actuator: http://localhost:8080/actuator/health, `/actuator/info`; ostali endpointi (npr. `/actuator/beans`, `/actuator/mappings`)
  zahtijevaju prijavu kao `admin`.
* REST s HTTP Basic autentikacijom:
  ```bash
  curl http://localhost:8080/api/knjige
  curl -u admin:admin123 -X POST -H "Content-Type: application/json" \
       -d '{"naslov":"Kiklop","autor":"Ranko Marinković","godinaIzdanja":1965}' http://localhost:8080/api/knjige
  ```

| Spring bez Boota (Dan 3) | Spring Boot (Dan 4) |
|--------------------------|---------------------|
| ručno navedene verzije 10+ biblioteka | `spring-boot-starter-parent` + starteri |
| `WebAppInitializer`, `RootConfig`, `WebConfig`, `web.xml` | `@SpringBootApplication` + `application.yml` |
| vanjski servlet kontejner / Jetty plugin, WAR | ugrađeni Tomcat, izvršni JAR |
| `EmbeddedDatabaseBuilder`, `JdbcClient`, SQL | auto-konfiguracija + Spring Data JPA repozitorij (bez SQL-a) |
| ručna prijava (sesija + interceptor) | Spring Security (bcrypt, CSRF, uloge, form login + HTTP Basic) |
| JSP | Thymeleaf |
| — | Actuator, DevTools, profili, `@ConfigurationProperties`, slice testovi |

**Vježbe:** (1) uključite virtualne dretve (`spring.threads.virtual.enabled=true`) i usporedite logove;
(2) dodajte vlastiti `HealthIndicator`; (3) dodajte paginaciju (`Pageable`) u REST API;
(4) zamijenite H2 PostgreSQL-om pomoću Docker Compose podrške (`spring-boot-docker-compose`).
