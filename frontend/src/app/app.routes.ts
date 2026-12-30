import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: 'inscription',
    title: 'Créer un compte',
    loadComponent: () => import('./features/auth/inscription').then((m) => m.Inscription),
  },
];
