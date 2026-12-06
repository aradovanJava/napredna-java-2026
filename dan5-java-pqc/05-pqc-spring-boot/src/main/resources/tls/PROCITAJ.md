# Razvojni TLS certifikat (SAMO ZA DEMO)

`server.p12` sadrži samopotpisani EC (P-256) certifikat za `localhost` i lozinku `tecaj2026`.
**Nikada ne koristite ovu datoteku izvan tečaja.** Novu možete generirati naredbom:

```bash
keytool -genkeypair -alias server -keyalg EC -groupname secp256r1 \
  -dname "CN=localhost" -ext "SAN=dns:localhost,ip:127.0.0.1" -validity 365 \
  -keystore server.p12 -storetype PKCS12 -storepass tecaj2026
```
