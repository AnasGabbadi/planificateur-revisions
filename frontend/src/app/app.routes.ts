import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    title: 'Planificateur de révisions',
    loadComponent: () => import('./features/accueil/accueil').then((m) => m.Accueil),
  },
  {
    path: 'inscription',
    title: 'Créer un compte',
    loadComponent: () => import('./features/auth/inscription').then((m) => m.Inscription),
  },
];
