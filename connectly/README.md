# Connectly

En community där kreatörer och företag hittar varandra. Examensarbete i backend Java (dec 2026 – jan 2027).

![CI](../../actions/workflows/ci.yml/badge.svg)

**Teknik:** Java 21 · Spring Boot 4 · Spring Security · Keycloak · PostgreSQL · JPA · Flyway · Thymeleaf · Spring Modulith · JUnit 5 · Testcontainers

## Kom igång

Du behöver **Java 21**, **Docker Desktop** (igång) och **IntelliJ IDEA**.

1. Öppna mappen i IntelliJ (File → Open → välj mappen `connectly`). Vänta tills Maven har laddat klart.
2. Kör `ConnectlyApplication` (grön play-knapp). Spring Boot startar då Postgres och Keycloak från `compose.yaml` automatiskt. Första gången tar det några minuter att ladda ner Docker-imagarna.
3. Gå till http://localhost:8080 och klicka **Logga in**.

| Användare | Lösenord | Roll |
|---|---|---|
| kreator | kreator | CREATOR |
| foretag | foretag | COMPANY |
| admin | admin | ADMIN |

Man kan också registrera ett nytt konto på inloggningssidan (får rollen CREATOR).

## Adresser

| Vad | Adress |
|---|---|
| Appen | http://localhost:8080 |
| Adminpanel (kräver ADMIN) | http://localhost:8080/admin |
| API-dokumentation (Swagger) | http://localhost:8080/swagger-ui.html |
| Hälsa | http://localhost:8080/actuator/health |
| Keycloak admin-konsol | http://localhost:8081 (admin / admin) |

## Testa API:t med en token

```bash
TOKEN=$(curl -s -d grant_type=password -d client_id=connectly-app -d client_secret=dev-secret-change-me \
  -d username=kreator -d password=kreator \
  http://localhost:8081/realms/connectly/protocol/openid-connect/token | jq -r .access_token)

curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/me
```

## Tester

```bash
./mvnw verify
```

Testerna startar en egen Postgres med Testcontainers (Docker måste vara igång). `ModularityTests` kontrollerar att modulerna håller sig till sina gränser och skriver moduldiagram till `target/spring-modulith-docs`.

## Struktur

```
se.connectly
├── user         inloggning via Keycloak, app_user, roller
├── profile      mediakit / företagsprofil        (kommer)
├── opportunity  uppdragstavla + ansökningar       (kommer)
├── event        event                             (kommer)
├── matching     "uppdrag för dig"                 (kommer)
├── admin        adminpanel
└── shared       säkerhet, felhantering, startsida
```

Databasändringar görs bara med nya Flyway-filer i `src` (`V2__...sql`, `V3__...sql`). Ändra aldrig en fil som redan har körts.

Mer om arkitekturen: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)

> Lösenord och client secret ovan är bara för lokal utveckling.
