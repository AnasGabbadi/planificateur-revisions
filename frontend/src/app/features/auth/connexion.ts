import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-connexion',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './connexion.html',
})
export class Connexion {
  private authService = inject(AuthService);
  private router = inject(Router);

  formulaire = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', Validators.required],
  });

  envoiEnCours = signal(false);
  erreur = signal('');

  connecter() {
    if (this.envoiEnCours()) {
      return;
    }
    this.erreur.set('');
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }

    this.envoiEnCours.set(true);
    this.authService.connecter(this.formulaire.getRawValue()).subscribe({
      next: () => this.router.navigate(['/mon-espace']),
      error: (reponse: HttpErrorResponse) => {
        this.envoiEnCours.set(false);
        this.erreur.set(
          reponse.status === 401
            ? 'E-mail ou mot de passe incorrect.'
            : 'La connexion a échoué. Réessayez dans un instant.',
        );
      },
    });
  }
}
