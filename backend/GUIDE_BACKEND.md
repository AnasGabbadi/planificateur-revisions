# Guide d'initialisation du backend

**Tâche Jira :** PR-17 — Initialiser le backend Spring Boot
**Responsable :** Wissal
**Dossier :** `backend/` du dépôt `planificateur-revisions`

À la fin de ce guide, le backend démarre, se connecte à PostgreSQL, répond sur `http://localhost:8080/api/health` et tourne aussi dans Docker.

---

## 1. Versions utilisées

| Outil | Version |
|---|---|
| Java (JDK) | 21 (LTS) |
| Spring Boot | 4.1.x (dernière 4.1 proposée sur start.spring.io) |
| Maven | fourni par le projet (`mvnw`), rien à installer |
| PostgreSQL | 17 (lancé avec Docker) |
| Docker Desktop | dernière version |

Vérifier Java :

```bash
java -version   # doit afficher 21
```

---

## 2. Créer la branche

Depuis la racine du dépôt :

```bash
git checkout main
git pull
git checkout -b feature/PR-17-init-backend
```

---

## 3. Générer le projet Spring Boot

1. Aller sur https://start.spring.io
2. Remplir :

| Champ | Valeur |
|---|---|
| Project | Maven |
| Language | Java |
| Spring Boot | 4.1.x (pas de SNAPSHOT ni M/RC) |
| Group | `com.planificateur` |
| Artifact | `backend` |
| Name | `backend` |
| Package name | `com.planificateur.backend` |
| Packaging | Jar |
| Java | 21 |

3. Ajouter ces dépendances (bouton **ADD DEPENDENCIES**) :
   - Spring Web
   - Spring Data JPA
   - PostgreSQL Driver
   - Spring Security
   - Validation
   - Spring Boot DevTools
4. Cliquer sur **GENERATE**, dézipper l'archive.
5. Copier **le contenu** du dossier `backend` dézippé dans le dossier `backend/` du dépôt (au même niveau que ce guide). Supprimer le fichier `.gitkeep` s'il existe.

Résultat attendu :

```
backend/
├── .mvn/
├── src/
├── mvnw
├── mvnw.cmd
├── pom.xml
├── GUIDE_BACKEND.md
├── Dockerfile
└── .dockerignore
```

---

## 4. Créer l'organisation des packages

Dans `src/main/java/com/planificateur/backend/`, créer ces dossiers :

```
config/       configuration (sécurité, CORS)
controller/   contrôleurs REST
dto/          objets échangés avec le frontend
model/        entités JPA (Utilisateur, Examen, Seance…)
repository/   interfaces Spring Data JPA
service/      logique métier (génération du planning…)
```

---

## 5. Configurer la base de données

Remplacer le contenu de `src/main/resources/application.properties` par :

```properties
spring.application.name=backend
server.port=8080

# Base de données (valeurs par défaut pour le poste local,
# remplacées par les variables d'environnement dans Docker)
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/planificateur}
spring.datasource.username=${DB_USER:planificateur}
spring.datasource.password=${DB_PASSWORD:planificateur}

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.open-in-view=false
```

---

## 6. Ajouter la configuration de sécurité temporaire

Spring Security bloque tout par défaut. En attendant les stories US1 et US2 (comptes et connexion), on autorise toutes les requêtes et on ouvre le CORS pour Angular (`http://localhost:4200`).

Créer `config/SecurityConfig.java` :

```java
package com.planificateur.backend.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    // TEMPORAIRE : tout est autorisé. À remplacer par l'authentification (US1, US2).
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
```

---

## 7. Ajouter un endpoint de test

Créer `controller/HealthController.java` :

```java
package com.planificateur.backend.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
```

---

## 8. Lancer en local

1. Démarrer PostgreSQL avec Docker, depuis la **racine** du dépôt :

   ```bash
   docker compose up -d db
   ```

2. Démarrer le backend, depuis `backend/` :

   ```bash
   ./mvnw spring-boot:run        # Linux / macOS
   mvnw.cmd spring-boot:run      # Windows
   ```

3. Tester dans le navigateur ou avec curl :

   ```bash
   curl http://localhost:8080/api/health
   # {"status":"UP"}
   ```

---

## 9. Lancer avec Docker

Le `Dockerfile` et le `.dockerignore` sont déjà dans `backend/`. Depuis la racine du dépôt :

```bash
docker compose up --build backend
```

Docker démarre PostgreSQL puis le backend. Le test `curl http://localhost:8080/api/health` doit répondre `{"status":"UP"}`.

Pour tout arrêter :

```bash
docker compose down
```

---

## 10. Pousser et ouvrir la pull request

```bash
git add backend
git commit -m "PR-17 : initialiser le backend Spring Boot"
git push -u origin feature/PR-17-init-backend
```

Sur GitHub, ouvrir une **pull request** vers `main` et demander une relecture. Dans Jira, passer PR-17 à « En cours » au début, puis à « Terminé » après la fusion.

---

## Checklist de fin

- [ ] Projet généré en Java 21 et Spring Boot 4.1.x
- [ ] Dépendances : Web, Data JPA, PostgreSQL Driver, Security, Validation, DevTools
- [ ] `application.properties` configuré avec les variables `DB_URL`, `DB_USER`, `DB_PASSWORD`
- [ ] `/api/health` répond `{"status":"UP"}` en local
- [ ] `docker compose up --build backend` fonctionne
- [ ] Pull request ouverte et relue
