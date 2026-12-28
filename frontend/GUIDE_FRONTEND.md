# Guide d'initialisation du frontend

**Tâche Jira :** PR-18 — Initialiser le frontend Angular
**Responsable :** Azami
**Dossier :** `frontend/` du dépôt `planificateur-revisions`

À la fin de ce guide, l'application Angular démarre sur `http://localhost:4200`, sait appeler le backend, et tourne aussi dans Docker derrière Nginx.

---

## 1. Versions utilisées

| Outil | Version |
|---|---|
| Node.js | 24 (LTS) |
| npm | fourni avec Node.js |
| Angular CLI et Angular | 22 |
| Docker Desktop | dernière version |

Installer Node.js 24 LTS depuis https://nodejs.org, puis vérifier :

```bash
node -v   # v24.x
npm -v
```

Installer Angular CLI :

```bash
npm install -g @angular/cli@22
ng version
```

---

## 2. Créer la branche

Depuis la racine du dépôt :

```bash
git checkout main
git pull
git checkout -b feature/PR-18-init-frontend
```

---

## 3. Générer le projet Angular

Le dossier `frontend/` existe déjà. Supprimer le fichier `.gitkeep` s'il y est, puis mettre de côté ce guide, le `Dockerfile`, le `nginx.conf` et le `.dockerignore` (les déplacer temporairement à la racine du dépôt), car `ng new` a besoin d'un dossier vide.

Depuis `frontend/` :

```bash
ng new frontend --directory . --routing --style=scss --ssr=false --skip-git
```

- `--directory .` : crée le projet dans le dossier courant
- `--skip-git` : le dépôt Git existe déjà à la racine
- `--ssr=false` : pas de rendu côté serveur, pas utile ici

Remettre ensuite le guide, le `Dockerfile`, le `nginx.conf` et le `.dockerignore` dans `frontend/`.

Résultat attendu :

```
frontend/
├── public/
├── src/
├── angular.json
├── package.json
├── tsconfig.json
├── GUIDE_FRONTEND.md
├── Dockerfile
├── nginx.conf
└── .dockerignore
```

> Important : le nom du projet doit rester **frontend**. Le `Dockerfile` copie le dossier `dist/frontend/browser`.

---

## 4. Créer l'organisation des dossiers

Dans `src/app/`, créer :

```
core/        services partagés (appels API), intercepteurs, guards
features/
  auth/        US1, US2 : inscription, connexion
  examens/     US3, US4 : liste et formulaire des examens
  planning/    US5 à US7 : disponibilités, génération, vue semaine
  progression/ US8 à US11 : séances cochées, progression, tableau de bord
shared/      composants réutilisables (boutons, cartes…)
```

---

## 5. Configurer l'adresse de l'API

Générer les fichiers d'environnement :

```bash
ng generate environments
```

`src/environments/environment.development.ts` (utilisé par `ng serve`) :

```ts
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api'
};
```

`src/environments/environment.ts` (utilisé par le build Docker) :

```ts
export const environment = {
  production: true,
  apiUrl: '/api'
};
```

En production, Nginx redirige `/api` vers le backend (voir `nginx.conf`), donc pas besoin de l'adresse complète.

---

## 6. Activer les appels HTTP

Dans `src/app/app.config.ts`, ajouter `provideHttpClient()` à la liste des providers :

```ts
import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';

import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient()
  ]
};
```

Garder les autres providers que `ng new` a déjà mis dans ce fichier.

---

## 7. Tester la connexion avec le backend

Créer un service :

```bash
ng generate service core/health
```

`src/app/core/health.service.ts` :

```ts
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

@Injectable({ providedIn: 'root' })
export class HealthService {
  private http = inject(HttpClient);

  check() {
    return this.http.get<{ status: string }>(`${environment.apiUrl}/health`);
  }
}
```

Dans le composant principal (`src/app/app.ts`), appeler `check()` au démarrage et afficher le statut, par exemple :

```ts
import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { HealthService } from './core/health.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  template: `
    <h1>Planificateur de révisions</h1>
    <p>Backend : {{ status() }}</p>
    <router-outlet />
  `
})
export class App {
  status = signal('vérification…');

  constructor() {
    inject(HealthService).check().subscribe({
      next: r => this.status.set(r.status),
      error: () => this.status.set('injoignable')
    });
  }
}
```

---

## 8. Lancer en local

Le backend doit tourner (voir `backend/GUIDE_BACKEND.md`). Depuis `frontend/` :

```bash
npm start      # équivalent de ng serve
```

Ouvrir http://localhost:4200 : la page doit afficher **Backend : UP**.

---

## 9. Lancer avec Docker

Le `Dockerfile`, le `nginx.conf` et le `.dockerignore` sont déjà dans `frontend/`. Depuis la racine du dépôt :

```bash
docker compose up --build
```

Docker démarre PostgreSQL, le backend et le frontend. Ouvrir http://localhost:8081 : la page doit afficher **Backend : UP**.

Pour tout arrêter :

```bash
docker compose down
```

---

## 10. Pousser et ouvrir la pull request

```bash
git add frontend
git commit -m "PR-18 : initialiser le frontend Angular"
git push -u origin feature/PR-18-init-frontend
```

Sur GitHub, ouvrir une **pull request** vers `main` et demander une relecture. Dans Jira, passer PR-18 à « En cours » au début, puis à « Terminé » après la fusion.

---

## Checklist de fin

- [ ] Node.js 24 et Angular CLI 22 installés
- [ ] Projet nommé `frontend`, avec routage et SCSS, sans SSR
- [ ] Dossiers `core`, `features`, `shared` créés
- [ ] Environnements configurés (`apiUrl`)
- [ ] `provideHttpClient()` ajouté
- [ ] http://localhost:4200 affiche « Backend : UP »
- [ ] `docker compose up --build` fonctionne et http://localhost:8081 affiche « Backend : UP »
- [ ] Pull request ouverte et relue
