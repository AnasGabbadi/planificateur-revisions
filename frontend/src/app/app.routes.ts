import { Routes } from '@angular/router';
import { authGuard, inviteGuard } from './core/auth.guard';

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
    canActivate: [inviteGuard],
    loadComponent: () => import('./features/auth/inscription').then((m) => m.Inscription),
  },
  {
    path: 'connexion',
    title: 'Se connecter',
    canActivate: [inviteGuard],
    loadComponent: () => import('./features/auth/connexion').then((m) => m.Connexion),
  },
  {
    path: 'mon-espace',
    title: 'Mon espace',
    canActivate: [authGuard],
    loadComponent: () => import('./features/auth/mon-espace').then((m) => m.MonEspace),
  },
  {
    path: 'examens',
    title: 'Mes examens',
    canActivate: [authGuard],
    loadComponent: () => import('./core/examens/examens').then((m) => m.Examens),
  },
];