# Dan 5 – Novosti u Javi i post-kvantna kriptografija

| Projekt | Sadržaj | Pokretanje |
|---------|---------|------------|
| `01-java-novosti` | Java 21–25: pattern matching, virtualne dretve, Stream Gatherers, `import module`, fleksibilni konstruktori, Scoped Values, kompaktne izvorne datoteke; preview: primitivni uzorci, strukturirana konkurentnost | `mvn compile exec:exec` ili Run na `SviPrimjeri`; `java src/main/java/Pozdrav.java` |
| `02-pqc-jdk` | ML-KEM, ML-DSA, KDF (HKDF), hibridni X25519+ML-KEM, TLS 1.3 s `X25519MLKEM768` (JDK 27), `keytool` s PQC ključevima | `mvn compile exec:java -Dexec.mainClass=hr.tecaj.pqc.MlKemDemo` (i `MlDsaDemo`, `HibridniKemDemo`, `TlsHibridDemo`, `PodrzaniAlgoritmi`); `./keytool-primjeri.sh` |
| `03-pqc-bouncycastle` | BC provider: ML-DSA, SLH-DSA, ML-KEM; PQC X.509 certifikati (ML-DSA CA); hibridni TLS preko BCJSSE na Javi 25 | `mvn compile exec:java -Dexec.mainClass=hr.tecaj.pqc.bc.HibridniTlsBcDemo` (i `BcAlgoritmiDemo`, `PqcCertifikatDemo`) |
| `04-pqc-spring` | PQC ključevi i servisi kao Spring beanovi (bez Boota), algoritmi iz konfiguracije | `mvn compile exec:java` |
| `05-pqc-spring-boot` | HTTPS preko SSL bundlea, odabir hibridnih TLS grupa za Tomcat, REST API za ML-DSA potpis i ML-KEM šifriranje, klijent | `mvn spring-boot:run`, zatim Run na `PqcKlijent` |

## Projekt 01 – preview primjeri i verzija JDK-a
*Preview* značajke Java prevoditelj dopušta samo kad je `release` jednak verziji JDK-a koji prevodi
(npr. na JDK 27 javlja grešku `invalid source release 25 with --enable-preview`). Zato su preview
primjeri (`PrimitivniUzorci`, `StrukturiranaKonkurentnost`) odvojeni u mapu `src/preview/java`:

| JDK | Što se gradi |
|-----|--------------|
| 25 | sve – Maven profil `preview-jdk25` aktivira se automatski i dodaje `--enable-preview` |
| 26, 27… | samo finalne značajke Jave 25; `SviPrimjeri` ispisuje da su preview primjeri preskočeni |

Profil možete isključiti i ručno: `mvn compile -P '!preview-jdk25'`. API preview značajki mijenja se
između verzija (npr. `StructuredTaskScope`), pa su primjeri pisani za JDK 25.

## Projekt 05 – profili za TLS grupe
| Profil | Grupe | JDK |
|--------|-------|-----|
| *(zadano)* | zadane grupe JDK-a (na JDK 27+ prva je `X25519MLKEM768`) | 25+ |
| `klasicno` | `x25519,secp256r1` | 25+ |
| `pqc-prijelaz` | `X25519MLKEM768,x25519,secp256r1` | **27+** |
| `pqc-strogo` | samo hibridne grupe | **27+** |

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=pqc-prijelaz
curl -k https://localhost:8443/api/pqc/info
# provjera iz preglednika: Chrome/Firefox već koriste X25519MLKEM768 (DevTools → Security)
# provjera OpenSSL-om 3.5+:  openssl s_client -connect localhost:8443 -groups X25519MLKEM768
```

> Spring Boot 4.2 u SSL bundleu još nema svojstvo za *named groups* (praćeno u spring-boot issue #46968),
> pa grupe postavljamo preko `TomcatConnectorCustomizer`-a ili globalno s `-Djdk.tls.namedGroups=...`.
