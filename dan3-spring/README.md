# Dan 3 – „Knjižnica” u Spring Frameworku (bez Spring Boota)

```bash
cd knjiznica-spring
mvn jetty:run        # http://localhost:8080
mvn test             # MockMvc testovi (bez servlet kontejnera)
```

| Dan 2 (servleti) | Dan 3 (Spring MVC) |
|------------------|--------------------|
| `web.xml` + `@WebServlet` za svaki servlet | `WebAppInitializer` registrira jedan `DispatcherServlet` |
| `AplikacijaListener` ručno stvara i povezuje objekte | IoC kontejner + DI (`RootConfig`, `@Service`, `@Repository`) |
| `switch (pathInfo)` | `@GetMapping("/{id}")`, `@PostMapping`, `@PathVariable` |
| `req.getParameter` + `Integer.parseInt` | `@ModelAttribute`, automatska konverzija tipova |
| `ValidatorKnjige` | Bean Validation (`@NotBlank`, `@Min`…) + `@Valid` + `BindingResult` |
| JDBC: `Connection`, `PreparedStatement`, `ResultSet`, `SQLException` | `JdbcClient` (+ prevođenje iznimki) |
| ručne transakcije | `@Transactional` |
| `AutorizacijaFilter` | `HandlerInterceptor` (`PrijavaInterceptor`) |
| ručna serijalizacija JSON-a | `@RestController`, `ResponseEntity`, `ProblemDetail` (RFC 9457) |
| ručno testiranje u pregledniku | `MockMvc` testovi |

**Što je i dalje „ručno”:** usklađivanje verzija biblioteka, konfiguracija `DataSource`-a, view resolvera,
validatora, poruka, vanjski servlet kontejner… — to rješava Spring Boot (Dan 4).

**Vježbe:** (1) dodajte `zanr` uz `@NotBlank`; (2) napravite `@Profile("dev")` bean koji ispisuje sve beanove;
(3) dodajte `@Scheduled` zadatak koji svake minute ispisuje broj knjiga (`@EnableScheduling`).
