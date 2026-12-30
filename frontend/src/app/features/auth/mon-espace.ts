import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';

/** Page privée provisoire, en attendant la page des examens (US3). */
@Component({
  selector: 'app-mon-espace',
  template: `
    <h1 class="h3">Mon espace</h1>
    <p>Vous êtes connecté.</p>
    <button type="button" class="btn btn-outline-danger" (click)="deconnecter()">Se déconnecter</button>
    @if (erreur()) {
      <div class="alert alert-danger mt-3" role="alert">{{ erreur() }}</div>
    }
  `,
})
export class MonEspace {
  private authService = inject(AuthService);
  private router = inject(Router);

  erreur = signal('');

  deconnecter() {
    this.authService.deconnecter().subscribe({
      next: () => this.router.navigate(['/connexion']),
      error: () => this.erreur.set('La déconnexion a échoué. Réessayez.'),
    });
  }
}
