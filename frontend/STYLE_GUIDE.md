# Guide de style du frontend

À lire avant de créer une page. Le but : que toutes les pages se ressemblent sans que chacun réécrive du CSS.

L'application utilise **Bootstrap 5.3** et **bootstrap-icons**. On n'ajoute ni ng-bootstrap, ni jQuery, ni autre bibliothèque de style.

---

## 1. Où se trouve quoi

| Élément | Emplacement |
|---|---|
| Thème (couleurs, police) et classes communes | `src/styles.scss` |
| Barre de navigation | `src/app/shared/layout/navbar.*` |
| Pied de page et état du backend | `src/app/shared/layout/footer.*` |
| Assemblage navbar + page + footer | `src/app/shared/layout/main-layout.*` |
| Routes | `src/app/app.routes.ts` |

**Ne recréez jamais de navbar, de footer ni de `container` dans une page.** Le layout les fournit déjà : votre page s'affiche à la place du `<router-outlet>`.

Pour changer une couleur, modifiez la variable dans `src/styles.scss` (`$primary`, `$secondary`, `$success`, `$danger`). Elles sont transmises à Bootstrap par le `@use ... with (...)` : pour régler une autre variable Bootstrap, ajoutez-la à cette liste.

---

## 2. Conventions

- **Une page = un composant** dans `src/app/features/<epic>/` (`auth`, `examens`, `planning`, `progression`).
- **Un seul `<h1>` par page.**
- **Pas de style inline** (`style="..."`). Utilisez d'abord les classes Bootstrap ; si elles ne suffisent pas, un fichier `.scss` à côté du composant.
- **Pas de couleur en dur** dans les pages : `text-danger`, `bg-primary`, `var(--bs-primary)`…
- **Pas de `innerHTML` ni de `bypassSecurityTrust...`** : affichez les données avec `{{ valeur }}`.
- **Vérifiez chaque page sur mobile** (environ 375 px de large).

| Besoin | Classes |
|---|---|
| Card de formulaire (480 px, centrée) | `card shadow-sm carte-formulaire` puis `card-body p-4` |
| Libellé, champ, liste déroulante | `form-label`, `form-control`, `form-select` |
| Champ en erreur | `is-invalid` sur le champ, `invalid-feedback` sur le message juste après |
| Action principale (une par écran) | `btn btn-primary` |
| Action secondaire | `btn btn-outline-secondary` |
| Suppression | `btn btn-outline-danger` |
| Envoi en cours | `spinner-border spinner-border-sm` dans le bouton désactivé |
| Message de réussite, d'erreur | `alert alert-success`, `alert alert-danger` |
| Tableau | `table table-hover align-middle`, dans un `<div class="table-responsive">` |
| Espacements | `mb-3` entre deux champs, `mb-4` après un titre, `p-4` dans une card, `gap-2` entre deux boutons |
| Icône | `<i class="bi bi-calendar-check" aria-hidden="true"></i>` |

Icônes disponibles : https://icons.getbootstrap.com. Un bouton qui ne contient qu'une icône doit avoir un `aria-label`.

---

## 3. Modèle de page

`src/app/features/examens/liste-examens.ts`

```ts
import { Component, signal } from '@angular/core';

@Component({
  selector: 'app-liste-examens',
  templateUrl: './liste-examens.html',
})
export class ListeExamens {
  examens = signal<{ id: number; matiere: string; date: string }[]>([]);
}
```

`src/app/features/examens/liste-examens.html`

```html
<div class="d-flex justify-content-between align-items-center mb-4">
  <h1 class="h3 mb-0">Mes examens</h1>
  <button type="button" class="btn btn-primary">
    <i class="bi bi-plus-lg me-1" aria-hidden="true"></i>Ajouter
  </button>
</div>

<div class="table-responsive">
  <table class="table table-hover align-middle">
    <thead>
      <tr>
        <th scope="col">Matière</th>
        <th scope="col">Date</th>
      </tr>
    </thead>
    <tbody>
      @for (examen of examens(); track examen.id) {
        <tr>
          <td>{{ examen.matiere }}</td>
          <td>{{ examen.date }}</td>
        </tr>
      } @empty {
        <tr>
          <td colspan="2" class="text-body-secondary">Aucun examen pour le moment.</td>
        </tr>
      }
    </tbody>
  </table>
</div>
```

---

## 4. Modèle de formulaire

Exemple complet, avec l'appel à l'API : `src/app/features/auth/inscription.ts` et `inscription.html`.

```ts
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  selector: 'app-formulaire-examen',
  imports: [ReactiveFormsModule],
  templateUrl: './formulaire-examen.html',
})
export class FormulaireExamen {
  formulaire = inject(NonNullableFormBuilder).group({
    matiere: ['', Validators.required],
  });

  envoiEnCours = signal(false);
  erreur = signal('');

  enregistrer() {
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }
    // Appeler le service ici : envoiEnCours à true avant l'appel, à false après la réponse
  }
}
```

```html
<div class="card shadow-sm carte-formulaire">
  <div class="card-body p-4">
    <h1 class="h3 mb-4">Ajouter un examen</h1>

    <form [formGroup]="formulaire" (ngSubmit)="enregistrer()" novalidate>
      @let matiere = formulaire.controls.matiere;

      <div class="mb-3">
        <label for="matiere" class="form-label">Matière</label>
        <input
          id="matiere"
          type="text"
          class="form-control"
          [class.is-invalid]="matiere.touched && matiere.invalid"
          formControlName="matiere"
          aria-describedby="matiere-erreur"
          [attr.aria-invalid]="matiere.touched && matiere.invalid"
        />
        <div id="matiere-erreur" class="invalid-feedback">
          @if (matiere.touched && matiere.hasError('required')) {
            La matière est obligatoire.
          }
        </div>
      </div>

      <button type="submit" class="btn btn-primary w-100" [disabled]="envoiEnCours()">
        @if (envoiEnCours()) {
          <span class="spinner-border spinner-border-sm me-2" aria-hidden="true"></span>
        }
        Enregistrer
      </button>

      @if (erreur()) {
        <div class="alert alert-danger mt-3 mb-0" role="alert">{{ erreur() }}</div>
      }
    </form>
  </div>
</div>
```

---

## 5. Ajouter une page et son lien dans la navbar

1. Ajoutez la route dans `src/app/app.routes.ts` :

   ```ts
   {
     path: 'examens',
     title: 'Mes examens',
     loadComponent: () =>
       import('./features/examens/liste-examens').then((m) => m.ListeExamens),
   },
   ```

2. Dans `src/app/shared/layout/navbar.ts`, passez `disponible` à `true` si le lien existe déjà, ou ajoutez une ligne à `liens` :

   ```ts
   { libelle: 'Mes examens', route: '/examens', disponible: true },
   ```

   Le lien devient cliquable, et il est mis en évidence quand la page est ouverte.

3. Mettez à jour la liste des liens grisés dans `src/app/shared/layout/main-layout.spec.ts`.

« Se connecter » est un bouton à part, dans `navbar.html` : pour l'US2, remplacez-le par un lien `routerLink="/connexion"`.

---

## 6. Avant d'ouvrir la pull request

```bash
npx prettier --write src
npm run build
npx ng test --watch=false
```
