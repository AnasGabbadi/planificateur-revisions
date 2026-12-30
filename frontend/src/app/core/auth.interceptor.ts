import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../environments/environment';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  if (!req.url.startsWith(environment.apiUrl)) {
    return next(req);
  }
  // withCredentials : envoie le cookie de session
  return next(req.clone({ withCredentials: true })).pipe(
    catchError((erreur: HttpErrorResponse) => {
      if (erreur.status === 401 && !req.url.includes('/auth/')) {
        router.navigate(['/connexion']);
      }
      return throwError(() => erreur);
    }),
  );
};
