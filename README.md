# Planificateur de révisions

[![CI](https://github.com/AnasGabbadi/planificateur-revisions/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/AnasGabbadi/planificateur-revisions/actions/workflows/ci.yml)

Application web qui aide un étudiant à organiser ses révisions : il saisit ses examens, génère un planning, coche les séances faites et suit sa progression.

Projet de fin de module **Développement agile**, réalisé en Scrum en 3 sprints d'une semaine. Remise le **18/01/2027**.

---

## Équipe

| Membre | Rôle |
|---|---|
| Anas | Scrum Master et développeur |
| Azami | Product Owner et développeur frontend |
| Wissal | Développeuse backend |
| Rida | Développeur |

---

## Technologies

| Partie | Technologie |
|---|---|
| Frontend | Angular 22, Node.js 24 LTS |
| Backend | Spring Boot 4.1, Java 21 LTS, Maven |
| Base de données | PostgreSQL 17 |
| Conteneurs | Docker, Docker Compose |
| Gestion de projet | Jira (Scrum) |

---

## Structure du dépôt

```
planificateur-revisions/
├── backend/              API REST Spring Boot
│   ├── Dockerfile
│   └── GUIDE_BACKEND.md  guide d'initialisation du backend
├── frontend/             application Angular
│   ├── Dockerfile
│   ├── nginx.conf
│   └── GUIDE_FRONTEND.md guide d'initialisation du frontend
├── docker-compose.yml    lance la base, le backend et le frontend
└── README.md
```

---

## Lancer le projet avec Docker

Prérequis : Docker Desktop.

```bash
git clone <lien-du-depot>
cd planificateur-revisions
docker compose up --build
```

| Service | Adresse |
|---|---|
| Application (frontend) | http://localhost:8081 |
| API (backend) | http://localhost:8080/api |
| Test de l'API | http://localhost:8080/api/health |
| PostgreSQL | localhost:5432 (base, utilisateur et mot de passe : `planificateur`) |

Arrêter :

```bash
docker compose down
```

---

## Lancer le projet en local (développement)

Prérequis : Java 21, Node.js 24, Angular CLI 22, Docker Desktop.

1. Base de données :

   ```bash
   docker compose up -d db
   ```

2. Backend (dans `backend/`) :

   ```bash
   ./mvnw spring-boot:run        # Windows : mvnw.cmd spring-boot:run
   ```

3. Frontend (dans `frontend/`) :

   ```bash
   npm install
   npm start
   ```

   Ouvrir http://localhost:4200

Les étapes détaillées sont dans [`backend/GUIDE_BACKEND.md`](backend/GUIDE_BACKEND.md) et [`frontend/GUIDE_FRONTEND.md`](frontend/GUIDE_FRONTEND.md).

---

## Fonctionnalités par sprint

| Sprint | Dates | Fonctionnalités |
|---|---|---|
| Sprint 1 | 28/12/2026 – 03/01/2027 | Création de compte, connexion, ajout et modification des examens |
| Sprint 2 | 04/01/2027 – 10/01/2027 | Disponibilités, génération du planning, vue par semaine |
| Sprint 3 | 11/01/2027 – 17/01/2027 | Séances cochées, progression par matière, tableau de bord, replanification |

Le détail des user stories et des critères d'acceptation est dans le backlog Jira.

---

## Règles de travail Git

- Ne jamais pousser directement sur `main`.
- Une branche par ticket Jira : `feature/PR-<numéro>-<description-courte>`
  Exemple : `feature/PR-7-ajouter-examen`
- Message de commit qui commence par le ticket : `PR-7 : ajouter le formulaire d'examen`
- Chaque branche est fusionnée par une **pull request**, relue par un autre membre de l'équipe.

### Definition of Done

Une story est terminée quand :

- le code est sur `main` après relecture ;
- les tests unitaires liés passent ;
- tous les critères d'acceptation sont vérifiés ;
- le Product Owner l'a validée en sprint review et le ticket Jira est à « Terminé ».