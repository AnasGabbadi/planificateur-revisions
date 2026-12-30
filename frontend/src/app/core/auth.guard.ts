import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService } from './auth.service';

/** Pages privées : réservées aux étudiants connectés. */
export const authGuard: CanActivateFn = () => {
  const router = inject(Router);
  return inject(AuthService)
    .utilisateurConnecte()
    .pipe(
      map(() => true),
      catchError(() => of(router.createUrlTree(['/connexion']))),
    );
};

/** Inscription et connexion : réservées aux visiteurs non connectés. */
export const inviteGuard: CanActivateFn = () => {
  const router = inject(Router);
  return inject(AuthService)
    .utilisateurConnecte()
    .pipe(
      map(() => router.createUrlTree(['/mon-espace'])),
      catchError(() => of(true)),
    );
};