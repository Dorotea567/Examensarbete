# Connectly – arkitektur

En **modulär monolit**: en enda Spring Boot-applikation (Java 21) som är uppdelad i tydliga moduler. Inloggning sköts helt av **Keycloak**, och data ligger i **PostgreSQL**. Allt körs lokalt med Docker Compose.

## Översikt

```mermaid
flowchart LR
    U[Användare<br/>webbläsare] -->|HTTPS| APP
    U -.->|inloggning| KC
    KC[Keycloak<br/>roller: CREATOR, COMPANY, ADMIN] -.->|identity provider| IG[Instagram]
    subgraph APP[Spring Boot-app · se.connectly]
        direction TB
        WEB[Webblager<br/>Thymeleaf-sidor + REST /api/v1]
        SEC[Spring Security<br/>OAuth2 Login / JWT]
        subgraph MOD[Moduler]
            USER[user]
            PROF[profile<br/>mediakit]
            OPP[opportunity<br/>uppdrag + ansökningar]
            EVT[event]
            MATCH[matching<br/>uppdrag för dig]
            ADM[admin]
        end
        WEB --> SEC --> MOD
    end
    APP -->|OIDC| KC
    MOD -->|JPA| DB[(PostgreSQL<br/>schema via Flyway)]
    KC --> KCDB[(Keycloak-databas)]
```

## Så flyter en inloggning

1. Användaren klickar "Logga in" och skickas till Keycloak.
2. Keycloak visar e-post/lösenord eller "Logga in med Instagram" (identity provider).
3. Keycloak skickar tillbaka användaren med en token. Spring Security läser roller ur token.
4. Första gången skapar modulen `user` en rad i `app_user` kopplad till Keycloak-id:t. Appen sparar aldrig lösenord.

## Moduler

| Modul | Ansvar |
|---|---|
| `user` | Koppling Keycloak-användare ↔ app_user, roller |
| `profile` | Kreatörsprofil som mediakit, företagsprofil |
| `opportunity` | Uppdragstavla: företag publicerar, kreatörer söker |
| `event` | Event och anmälningar |
| `matching` | "Uppdrag för dig" baserat på profilens taggar/nisch |
| `admin` | Enkel adminpanel (endast roll ADMIN) |
| `shared` | Gemensamt: felhantering, bas-klasser, konfiguration |

Regel: en modul får bara använda en annan moduls **publika service** eller lyssna på dess **events**, aldrig gå direkt på dess repository. Spring Modulith verifierar detta i ett test.

Inuti varje modul: `web` (controllers) → `service` (affärslogik) → `domain` + `repository` (JPA).

## Teknikval

| Del | Val | Varför |
|---|---|---|
| Språk/ramverk | Java 21, Spring Boot 4 | Kursens fokus, stort ekosystem |
| Inloggning | Keycloak (OIDC) | Roller, social login och säkerhet utan egen lösenordshantering |
| Databas | PostgreSQL + JPA + Flyway | Versionsstyrt schema, relationsdata passar uppdrag/ansökningar |
| Frontend | Thymeleaf (förslag) | Minst arbete, allt i samma app; REST-API finns ändå för ev. React senare |
| Test | JUnit 5, Testcontainers | Testar mot riktig Postgres |
| API-dok | springdoc-openapi | Swagger UI blir API-dokumentationen i leveransen |
| CI | GitHub Actions | Bygger och testar vid varje push |

## Risk att känna till

Instagram stängde sitt gamla "Basic Display API" i december 2024, och Keycloaks inbyggda Instagram-provider bygger på det. Instagram-login går i dag via Metas "Instagram API with Instagram Login", som bara fungerar för business- och kreatörskonton. Planera in en spike i epic 2 för att testa det tidigt, och ha Google eller e-post som reserv.
