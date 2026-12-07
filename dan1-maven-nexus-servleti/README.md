# Dan 1 – Maven, Maven Central, Nexus i uvod u servlete

## 01-maven-osnove
Jednostavan JAR projekt: GAV koordinate, ovisnosti i *scope*, BOM, pluginovi, *resource filtering*, profili.

```bash
cd 01-maven-osnove
mvn clean package                 # validate → compile → test → package
java -jar target/maven-osnove-1.0.0-SNAPSHOT.jar
mvn package -Pprodukcija          # aktivacija profila (pogledajte target/classes/aplikacija.properties)
mvn dependency:tree               # stablo (tranzitivnih) ovisnosti
mvn help:effective-pom            # konačni POM nakon nasljeđivanja
mvn exec:java                     # pokretanje bez pakiranja
```

**Vježbe:** dodajte ovisnost `com.google.guava:guava` (pronađite je na https://central.sonatype.com),
napišite test koji je koristi i pogledajte `~/.m2/repository`.

## 02-maven-multimodul
Roditeljski POM (`packaging=pom`) s modulima `knjiznica-model` i `knjiznica-cli`,
`dependencyManagement` / `pluginManagement`, reactor.

```bash
cd 02-maven-multimodul                  # VAŽNO: naredbe s -pl pokrećite iz ove mape
mvn clean install                       # gradi oba modula ispravnim redoslijedom
mvn -pl knjiznica-cli exec:java -Dexec.args="krleža"   # radi tek nakon install-a
mvn -pl knjiznica-model test            # samo jedan modul
```
> `-pl` traži modul u *trenutnom* reactoru: pokrenuto iz korijena repozitorija ili iz `dan1-maven-nexus-servleti`
> javlja „Could not find the selected project in the reactor”. `exec:java` na jednom modulu treba `knjiznica-model`
> iz `~/.m2`, pa je potreban `mvn install`. Ako Windows konzola pokvari „ž”, upišite `krle` ili prije pokrenite `chcp 65001`.

## 03-nexus-docker – lokalni Nexus repozitorij
```bash
cd 03-nexus-docker
docker compose up -d                    # prvo pokretanje traje 1–3 minute
./nexus-lozinka.sh                      # (Windows: .\nexus-lozinka.ps1) početna admin lozinka
```
1. Otvorite http://localhost:8081, prijavite se kao `admin`, u čarobnjaku postavite lozinku **`admin123`**
   i omogućite *anonymous access*.
2. Pogledajte repozitorije: `maven-central` (proxy), `maven-releases` / `maven-snapshots` (hosted), `maven-public` (group).
3. Koristite priloženi `settings.xml` (mirror na `maven-public` + vjerodajnice). Obje naredbe pokrenite
   iz mape `03-nexus-docker`; `-f` bira projekt, pa nije potreban `cd` (radi jednako u bashu, PowerShellu i cmd-u):
   ```bash
   mvn -s settings.xml -f nexus-demo-lib clean deploy               # objava u maven-snapshots
   mvn -s settings.xml -f nexus-klijent -U compile exec:java        # preuzima biblioteku iz Nexusa
   ```
   Ako `exec:java` javi „on project nexus-demo-lib: The parameter 'mainClass' is missing”, naredba je
   pokrenuta u mapi biblioteke umjesto klijenta (npr. `cd` nije izvršen jer Windows PowerShell 5.1 ne
   podržava `&&`). Biblioteka nema glavnu klasu; pokreće se samo klijent.
4. U Nexusu (Browse → maven-public) provjerite da su preuzete biblioteke s Maven Centrala sada u cacheu.

U IntelliJ-u: **Settings → Build Tools → Maven → User settings file** → odaberite `settings.xml`
(ili ga kopirajte u `~/.m2/settings.xml`).

**Provjera da Maven ide preko Nexusa** (iz mape `01-maven-osnove`; zaseban, prazan lokalni repozitorij
da se preuzimanje vidi bez brisanja `~/.m2`):
```bash
# Linux / macOS
mvn -s ../03-nexus-docker/settings.xml -Dmaven.repo.local=/tmp/m2-nexus clean compile
```
```powershell
# Windows PowerShell (u cmd-u: -Dmaven.repo.local=%TEMP%\m2-nexus)
mvn -s ..\03-nexus-docker\settings.xml "-Dmaven.repo.local=$env:TEMP\m2-nexus" clean compile
```
Ispis treba sadržavati `Downloading from nexus: http://localhost:8081/repository/maven-public/...`.
Lokalni repozitorij **ne smije biti unutar `target/`**: `clean` bi tada brisao i JAR-ove pluginova koje
Maven upravo koristi (na Windowsu: „Failed to delete … maven-shared-utils-….jar”).

## 04-prvi-servlet
```bash
cd 04-prvi-servlet
mvn jetty:run          # http://localhost:8080
mvn package            # target/prvi-servlet.war -> može se kopirati u Tomcat 11 (webapps/)
```
Sadrži: `@WebServlet`, `doGet`/`doPost`, parametri zahtjeva, statusni kodovi, `web.xml`,
init/context parametri i životni ciklus servleta (`init` → `service` → `destroy`).
