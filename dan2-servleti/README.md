# Dan 2 – Aplikacija „Knjižnica” sa servletima

```bash
cd knjiznica-servlet
mvn jetty:run        # http://localhost:8080
mvn test             # JUnit testovi DAO sloja i validatora
mvn package          # target/knjiznica.war za Tomcat 11 / Jetty 12
```

| Značajka | Gdje |
|----------|------|
| Ručno povezivanje objekata pri pokretanju (`ServletContextListener`) | `web/listener/AplikacijaListener` |
| Brojanje aktivnih sesija (`HttpSessionListener`) | `web/listener/SesijaListener` |
| „Front controller” servlet i ručno usmjeravanje po `pathInfo` | `web/KnjigaServlet` |
| JSP + JSTL + EL, zajedničko zaglavlje/podnožje (`include-prelude`) | `webapp/WEB-INF/jsp` |
| Forward vs. redirect, POST-Redirect-GET, flash poruke | `KnjigaServlet` |
| Ručna validacija forme | `servis/ValidatorKnjige` |
| Prijava, `HttpSession`, `changeSessionId()`, kolačići | `web/PrijavaServlet`, `OdjavaServlet` |
| Filteri: kodiranje, logiranje, autorizacija | `web/filter` |
| REST API (JSON preko Jacksona) | `api/KnjigaApiServlet` |
| JDBC DAO s connection poolom (H2) | `dao/` |
| Prilagođene stranice za greške | `web.xml`, `greska.jsp` |

Isprobajte REST API:
```bash
curl http://localhost:8080/api/knjige
curl http://localhost:8080/api/knjige/1
curl -X POST -H "Content-Type: application/json" \
     -d '{"naslov":"Kiklop","autor":"Ranko Marinković","godinaIzdanja":1965}' http://localhost:8080/api/knjige
curl -X DELETE http://localhost:8080/api/knjige/7
```

**Vježbe:** (1) dodajte polje `zanr` (tablica, model, DAO, forma, popis); (2) dodajte straničenje popisa;
(3) zaštitite REST metode POST/DELETE filterom koji provjerava zaglavlje `X-API-Key`.
