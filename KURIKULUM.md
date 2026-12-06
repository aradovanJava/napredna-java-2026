# Kurikulum – Tečaj napredne Jave (5 dana)

**Ciljna skupina:** programeri s osnovnim znanjem Jave (sintaksa, OOP, kolekcije, iznimke).
**Trajanje:** 5 dana × ~7 sati rada (09:00 – 17:00, pauze 10:30–10:45, 12:30–13:30, 15:00–15:15).
**Pristup:** svaka cjelina = kratko predavanje (≈ 30 %) + vođeni primjer i samostalna vježba u IntelliJ-u (≈ 70 %).
**Nit vodilja:** ista aplikacija „Knjižnica” razvija se tri puta – servleti → Spring → Spring Boot.

---

## Dan 1 – Maven, Maven Central, Nexus i uvod u servlete
**Ishodi:** polaznik razumije kako Maven gradi projekt i rješava ovisnosti, zna podići vlastiti Nexus i
objaviti artefakt, te razumije osnovni model servleta.

| Vrijeme | Cjelina | Praktični rad |
|---------|---------|---------------|
| 09:00 – 09:30 | Uvod u tečaj, provjera okruženja (JDK 25, IntelliJ, Docker, Git) | kloniranje repozitorija, otvaranje u IntelliJ-u |
| 09:30 – 10:30 | Maven: POM, GAV, konvencije mapa, životni ciklus i faze, pluginovi i ciljevi | `01-maven-osnove`: `mvn package`, `exec:java`, `help:effective-pom` |
| 10:45 – 11:30 | Ovisnosti: *scope*, tranzitivnost, *nearest wins*, isključivanje, BOM; **Maven Central** – kako radi, `~/.m2`, sigurnost lanca opskrbe | `dependency:tree`, dodavanje biblioteke s central.sonatype.com |
| 11:30 – 12:30 | Višemodulni projekti, `dependencyManagement`, `pluginManagement`, profili, *resource filtering* | `02-maven-multimodul` |
| 13:30 – 15:00 | **Nexus Repository** u Dockeru: proxy/hosted/group repozitoriji, `settings.xml` (mirror, server), `mvn deploy`, release vs. snapshot | `03-nexus-docker` |
| 15:15 – 16:45 | Uvod u web: HTTP, servlet kontejner, Servlet API, `HttpServlet`, životni ciklus, WAR, Jetty Maven plugin | `04-prvi-servlet` |
| 16:45 – 17:00 | Sažetak, pitanja, priprema za Dan 2 | |

## Dan 2 – Razvoj web aplikacije pomoću servleta
**Ishodi:** polaznik zna samostalno izraditi CRUD web aplikaciju samo pomoću Servlet API-ja, JSP-a i JDBC-a
te razumije probleme koje okviri poput Springa rješavaju.

| Vrijeme | Cjelina | Praktični rad |
|---------|---------|---------------|
| 09:00 – 09:45 | Arhitektura aplikacije (slojevi: web – servis – DAO), model, H2 baza | pregled projekta `knjiznica-servlet` |
| 09:45 – 10:30 | JDBC i DAO uzorak, connection pool, `ServletContextListener` (ručni DI) | `JdbcKnjigaDao`, testovi DAO-a |
| 10:45 – 12:30 | Servlet kao *front controller*, JSP + EL + JSTL, forward vs. redirect, PRG uzorak | popis, detalji, forma za unos/uređivanje |
| 13:30 – 14:15 | Forme i validacija, obrada grešaka, prilagođene stranice za greške | `ValidatorKnjige`, `greska.jsp` |
| 14:15 – 15:00 | Sesije, prijava/odjava, kolačići, sigurnost (XSS, session fixation, open redirect) | `PrijavaServlet`, „zapamti me” |
| 15:15 – 16:00 | Filteri i listeneri, redoslijed filtera | kodiranje, logiranje, autorizacija |
| 16:00 – 16:45 | REST API sa servletima i Jacksonom, testiranje curl-om | `KnjigaApiServlet` |
| 16:45 – 17:00 | Deploy WAR-a na Tomcat 11; što nam je bilo teško? (uvod u Spring) | |

## Dan 3 – Ista aplikacija u Spring Frameworku (bez Spring Boota)
**Ishodi:** polaznik razumije IoC/DI, Spring MVC i rad s bazom u Springu te zna argumentirati prednosti
u odnosu na čiste servlete.

| Vrijeme | Cjelina | Praktični rad |
|---------|---------|---------------|
| 09:00 – 10:30 | Spring IoC kontejner: beanovi, `@Configuration`/`@Bean`, `@Component` skeniranje, DI kroz konstruktor, scope i životni ciklus, `@PropertySource`, profili | `RootConfig`, mali konzolni primjer |
| 10:45 – 11:30 | Spring MVC: `DispatcherServlet`, `WebApplicationInitializer`, root i web kontekst, view resolver | `WebAppInitializer`, `WebConfig` |
| 11:30 – 12:30 | Kontroleri: `@GetMapping`/`@PostMapping`, `@PathVariable`, `@RequestParam`, `Model`, redirect i flash atributi | migracija `KnjigaServlet` → `KnjigaController` |
| 13:30 – 14:15 | Validacija (Bean Validation), `BindingResult`, Spring form tagovi, `MessageSource` | forma s greškama |
| 14:15 – 15:00 | Pristup podacima: `JdbcClient`, prevođenje iznimki, `@Transactional` (AOP proxy) | `KnjigaRepozitorij`, `KnjigaServis` |
| 15:15 – 16:00 | Interceptori, `@ControllerAdvice`, REST: `@RestController`, `ResponseEntity`, `ProblemDetail` | `PrijavaInterceptor`, `KnjigaRestController` |
| 16:00 – 16:45 | Testiranje: Spring TestContext, MockMvc | `KnjigaControllerTest` |
| 16:45 – 17:00 | Usporedba servleti vs. Spring; što je još „ručno”? | |

## Dan 4 – Ista aplikacija u Spring Bootu
**Ishodi:** polaznik zna izraditi, konfigurirati, osigurati, testirati i zapakirati Spring Boot aplikaciju
te razumije auto-konfiguraciju.

| Vrijeme | Cjelina | Praktični rad |
|---------|---------|---------------|
| 09:00 – 10:00 | Spring Boot: starteri, parent POM, auto-konfiguracija (`@Conditional…`), ugrađeni Tomcat, start.spring.io | izrada projekta, pokretanje |
| 10:00 – 10:30 | Konfiguracija: `application.yml`, profili, `@ConfigurationProperties`, varijable okruženja | `KnjiznicaSvojstva`, profil `prod` |
| 10:45 – 12:00 | Spring Data JPA: entiteti, repozitoriji, izvedeni upiti, `@Query`, H2 konzola | `KnjigaRepozitorij` |
| 12:00 – 12:30 | Thymeleaf: izrazi, fragmenti, forme (`th:object`, `th:field`) | predlošci |
| 13:30 – 15:00 | Spring Security: `SecurityFilterChain`, form login, HTTP Basic, uloge, bcrypt, CSRF | `SigurnosnaKonfiguracija` |
| 15:15 – 15:45 | Actuator, DevTools, logiranje, virtualne dretve | `/actuator/*` |
| 15:45 – 16:30 | Testiranje: `@SpringBootTest`, `@DataJpaTest`, `@WithMockUser` | testovi |
| 16:30 – 17:00 | Pakiranje: izvršni JAR, `build-image`; **usporedba sve tri verzije** | |

## Dan 5 – Novosti u Javi i post-kvantna kriptografija
**Ishodi:** polaznik poznaje ključne novosti Jave 21–27, razumije kvantnu prijetnju i zna implementirati
ML-KEM / ML-DSA te hibridni TLS u Javi, Springu i Spring Bootu.

| Vrijeme | Cjelina | Praktični rad |
|---------|---------|---------------|
| 09:00 – 09:30 | Model izdavanja Jave, LTS (21, 25), Java 26 i 27 | |
| 09:30 – 10:30 | Jezik: records, sealed, pattern matching, `_`, kompaktne datoteke i `void main()`, `import module`, fleksibilni konstruktori, primitivni uzorci (preview) | `01-java-novosti` |
| 10:45 – 11:30 | Konkurentnost i API: virtualne dretve, Scoped Values, strukturirana konkurentnost, Stream Gatherers; JVM: compact object headers, AOT cache, G1 | `01-java-novosti` |
| 11:30 – 12:30 | **Kvantna prijetnja**: Shor i Grover, „harvest now, decrypt later”, NIST FIPS 203/204/205, rokovi (EU, NIST, NSA) | rasprava: inventura kriptografije u vlastitim sustavima |
| 13:30 – 14:30 | PQC u JDK-u: ML-KEM (KEM API), ML-DSA, KDF API, hibridni pristup, `keytool`, TLS 1.3 `X25519MLKEM768` (JEP 527) | `02-pqc-jdk` |
| 14:30 – 15:00 | Bouncy Castle: SLH-DSA, PQC certifikati, hibridni TLS na Javi 25 | `03-pqc-bouncycastle` |
| 15:15 – 16:30 | PQC u Springu i Spring Bootu: beanovi i kripto-agilnost, SSL bundle, TLS grupe za Tomcat, REST API | `04-pqc-spring`, `05-pqc-spring-boot` |
| 16:30 – 17:00 | Plan migracije na PQC, završni kviz, zatvaranje tečaja | |
