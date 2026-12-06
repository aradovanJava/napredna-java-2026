# Tečaj napredne Jave 2026 – demo primjeri

Petodnevni tečaj razvoja web aplikacija u Javi: od **Mavena** i **servleta**, preko **Spring Frameworka**,
do **Spring Boota**, te završno **novosti u Javi 25–27** i **post-kvantne kriptografije (PQC)**.
Kroz dane 2–4 razvija se **ista aplikacija „Knjižnica”** kako bi se jasno vidjele prednosti svakog pristupa.

Detaljan raspored po satima: **[KURIKULUM.md](KURIKULUM.md)** · Prezentacije: **[prezentacije/](prezentacije/)**

| Dan | Tema | Mapa | Pokretanje |
|-----|------|------|------------|
| 1 | Maven, Maven Central, lokalni Nexus (Docker), uvod u servlete | [`dan1-maven-nexus-servleti`](dan1-maven-nexus-servleti) | `mvn package`, `docker compose up -d`, `mvn jetty:run` |
| 2 | Knjižnica – Servlet API + JSP | [`dan2-servleti/knjiznica-servlet`](dan2-servleti/knjiznica-servlet) | `mvn jetty:run` → http://localhost:8080 |
| 3 | Knjižnica – Spring MVC **bez** Boota | [`dan3-spring/knjiznica-spring`](dan3-spring/knjiznica-spring) | `mvn jetty:run` → http://localhost:8080 |
| 4 | Knjižnica – Spring Boot | [`dan4-spring-boot/knjiznica-boot`](dan4-spring-boot/knjiznica-boot) | `mvn spring-boot:run` → http://localhost:8080 |
| 5 | Novosti u Javi + post-kvantna kriptografija | [`dan5-java-pqc`](dan5-java-pqc) | vidi README u mapi |

## Preduvjeti

| Alat | Verzija | Napomena |
|------|---------|----------|
| JDK | **25 (LTS)** | npr. Eclipse Temurin 25; za primjer hibridnog TLS-a u JDK-u potreban je **JDK 27** |
| IntelliJ IDEA | 2025.3+ | dovoljna je besplatna (Community) razina |
| Maven | 3.9+ | ugrađen u IntelliJ (ili `mvn` u terminalu) |
| Docker Desktop | aktualna | samo za lokalni Nexus (Dan 1) |
| Git | aktualna | |

## Otvaranje u IntelliJ IDEA

1. `git clone https://github.com/aradovanJava/napredna-java-2026.git`
2. IntelliJ → **File → Open…** → odaberite mapu repozitorija (korijenski `pom.xml` uvozi sve projekte)
   ili odaberite pojedinačnu mapu dana/projekta.
3. **File → Project Structure → SDK:** odaberite JDK 25 (IntelliJ ga može i preuzeti: *Add SDK → Download JDK*).
4. Web aplikacije (Dan 1–3) pokrećite iz prozora **Maven → Plugins → jetty → `jetty:run`**,
   a Spring Boot aplikacije desnim klikom na klasu s `main` metodom → **Run**.

Cijeli repozitorij možete izgraditi i testirati jednom naredbom: `mvn clean verify`.
Build radi na **JDK 25 i na novijim JDK-ovima (npr. 27)**. Jedina razlika: *preview* primjeri u
`dan5-java-pqc/01-java-novosti` prevode se samo na JDK 25 (vidi README Dana 5); na novijem JDK-u se preskaču.

## Demo korisnici (Dan 2–4)

| Korisnik | Lozinka | Uloga |
|----------|---------|-------|
| `admin` | `admin123` | ADMIN (smije brisati) |
| `polaznik` | `java2026` | USER |

> Svi ključevi, lozinke i certifikati u repozitoriju služe **isključivo za učenje** i ne smiju se koristiti u produkciji.

## Korištene verzije (prosinac 2026.)

Java 25 LTS (+ pregled Jave 26 i 27) · Jakarta EE 11 (Servlet 6.1) · Jetty 12.1 · Spring Framework 7.1 ·
Spring Boot 4.2 · Spring Security 7 · Hibernate 7 · Jackson 3 · H2 2.5 · JUnit 6 · Bouncy Castle 1.87
