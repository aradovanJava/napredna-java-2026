#!/usr/bin/env bash
# keytool (JDK 24+) podržava ML-DSA i ML-KEM ključeve i certifikate.
set -e
mkdir -p target/kljucevi && cd target/kljucevi

# 1) Samopotpisani ML-DSA-65 certifikat (CA)
keytool -genkeypair -alias ca -keyalg ML-DSA-65 -dname "CN=Tecaj PQC CA" \
  -ext bc:c -validity 365 -keystore pqc.p12 -storepass tecaj2026

# 2) ML-KEM-768 ključ za server – certifikat potpisuje CA (KEM ključ se ne može sam potpisati)
keytool -genkeypair -alias kem -keyalg ML-KEM-768 -dname "CN=localhost" \
  -signer ca -validity 365 -keystore pqc.p12 -storepass tecaj2026

# 3) Pregled
keytool -list -v -keystore pqc.p12 -storepass tecaj2026 | grep -E "Alias|Signature algorithm|Subject Public Key"

# 4) Izvoz CA certifikata u PEM
keytool -exportcert -rfc -alias ca -keystore pqc.p12 -storepass tecaj2026 -file ca.pem
echo "Gotovo: target/kljucevi/pqc.p12 i ca.pem"
