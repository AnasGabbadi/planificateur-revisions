import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-inscription',
  imports: [ReactiveFormsModule],
  templateUrl: './inscription.html',
  styleUrl: './inscription.scss',
})
export class Inscription {
  private authService = inject(AuthService);

  formulaire = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
    motDePasse: ['', [Validators.required, Validators.minLength(8)]],
  });

  envoiEnCours = signal(false);
  erreur = signal('');
  emailCree = signal('');

  inscrire() {
    if (this.envoiEnCours()) {
      return;
    }
    this.erreur.set('');
    this.emailCree.set('');
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }

    this.envoiEnCours.set(true);
    this.authService.inscrire(this.formulaire.getRawValue()).subscribe({
      next: (utilisateur) => {
        this.envoiEnCours.set(false);
        this.emailCree.set(utilisateur.email);
        this.formulaire.reset();
      },
      error: (reponse: HttpErrorResponse) => {
        this.envoiEnCours.set(false);
        this.erreur.set(this.messageErreur(reponse));
      },
    });
  }

  private messageErreur(reponse: HttpErrorResponse): string {
    if (reponse.status === 409) {
      return 'Cette adresse e-mail est déjà utilisée.';
    }
    if (reponse.status === 400) {
      const details = Object.values<string>(reponse.error?.erreurs ?? {});
      return details.join(' ') || 'Les données saisies sont invalides.';
    }
    return 'Le compte n’a pas pu être créé. Réessayez dans un instant.';
  }
}
