import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-examens',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './examens.html',
})
export class Examens {
  private http = inject(HttpClient);

  // Note : l'utilisateur est identifié via Spring Security session (withCredentials: true)
  // Le signal n'est plus bloqué sur utilisateur() qui était toujours null

  examenMatiere = '';
  examenDate = '';
  examenDifficulte = 1;
  examenFormMatiereError = false;
  examenFormDateError = false;
  examenFormDifficulteError = false;
  erreur = signal('');
  success = signal('');

  examensEtudiant = signal<ExamenResponse[]>([]);

  today = new Date().toISOString().split('T')[0];
  tomorrow = new Date(Date.now() + 86400000).toISOString().split('T')[0];

  ngOnInit(): void {
    this.chargerExamens();
  }

  chargerExamens() {
    // L'utilisateur est identifié via la session Spring Security côté backend
    // L'authentification est gérée par le cookie JSESSIONID et withCredentials: true
    this.http
      .get<ExamenResponse[]>(`${environment.apiUrl}/examens`, {
        withCredentials: true,
      })
      .subscribe({
        next: (data) => this.examensEtudiant.set(data),
        error: (err) =>
          this.erreur.set(
            'Impossible de charger les examens. Veuillez vous reconnecter.',
          ),
      });
  }

  ajouterExamen(form: NgForm) {
    this.erreur.set('');
    this.success.set('');
    // Lecture directe des valeurs depuis le formulaire (maintenant peuplé grâce à ngModel)
    const rawValue = form.value;

    // Conversion en nombre et validation de la difficulté
    const difficulteNum = Number(rawValue?.difficulte);
    this.examenFormMatiereError = !rawValue?.matiere || rawValue.matiere.trim() === '';
    this.examenFormDateError = !rawValue?.date;
    this.examenFormDifficulteError = Number.isNaN(difficulteNum) || difficulteNum < 1 || difficulteNum > 3;

    if (this.examenFormMatiereError || this.examenFormDateError || this.examenFormDifficulteError) {
      this.erreur.set('Veuillez corriger les erreurs du formulaire.');
      return;
    }

  const demande = {
  matiere: rawValue.matiere.trim(),
  date: rawValue.date,
  difficulte: difficulteNum,
};
    this.http
      .post<ExamenResponse[]>(
        `${environment.apiUrl}/examens`,
        demande,
        { withCredentials: true },
      )
      .subscribe({
        next: () => {
          this.success.set('Examen ajouté avec succès !');
          form.resetForm();
          this.chargerExamens();
        },
        error: (err) => {
          this.erreur.set(
            err.error?.message || 'Erreur lors de l\'ajout de l\'examen.'
          );
        },
      });
  }
}

interface ExamenResponse {
  id: number;
  matiere: string;
  date: string;
  difficulte: number;
}