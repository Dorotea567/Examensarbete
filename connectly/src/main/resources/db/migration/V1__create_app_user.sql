-- Appens egen användartabell. Inloggning och lösenord ligger i Keycloak;
-- här sparas bara kopplingen (keycloak_id) och sådant appen behöver.
CREATE TABLE app_user
(
    id           UUID PRIMARY KEY,
    keycloak_id  VARCHAR(255) NOT NULL UNIQUE,
    email        VARCHAR(255) NOT NULL,
    display_name VARCHAR(255),
    role         VARCHAR(20)  NOT NULL CHECK (role IN ('CREATOR', 'COMPANY', 'ADMIN')),
    created_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);
