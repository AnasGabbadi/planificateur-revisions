import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs';
import { environment } from '../../environments/environment';

export interface InscriptionRequest {
  email: string;
  motDePasse: string;
}

export interface Utilisateur {
  id: number;
  email: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);

  /** null tant que personne n'est connecté. */
  utilisateur = signal<{ email: string } | null>(null);

  inscrire(demande: InscriptionRequest) {
    return this.http.post<Utilisateur>(`${environment.apiUrl}/auth/register`, demande);
  }

  connecter(demande: InscriptionRequest) {
    return this.http
      .post<{ email: string }>(`${environment.apiUrl}/auth/login`, demande)
      .pipe(tap((u) => this.utilisateur.set(u)));
  }

  deconnecter() {
    return this.http
      .post<void>(`${environment.apiUrl}/auth/logout`, null)
      .pipe(tap(() => this.utilisateur.set(null)));
  }

  utilisateurConnecte() {
    return this.http.get<{ email: string }>(`${environment.apiUrl}/auth/me`).pipe(
      tap({
        next: (u) => this.utilisateur.set(u),
        error: () => this.utilisateur.set(null),
      }),
    );
  }
}