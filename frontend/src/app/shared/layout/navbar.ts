import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/auth.service';

interface LienNavigation {
  libelle: string;
  route: string;
  /** false tant que la page n'existe pas : le lien est affiché grisé. */
  disponible: boolean;
}

@Component({
  selector: 'app-navbar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './navbar.html',
})
export class Navbar {
  authService = inject(AuthService);
  private router = inject(Router);

  liens: LienNavigation[] = [
    { libelle: 'Accueil', route: '/', disponible: true },
    { libelle: 'Mes examens', route: '/examens', disponible: false },
    { libelle: 'Planning', route: '/planning', disponible: false },
    { libelle: 'Progression', route: '/progression', disponible: false },
  ];

  constructor() {
    // Retrouve la session après un rafraîchissement de la page
    this.authService.utilisateurConnecte().subscribe({ error: () => {} });
  }

  deconnecter() {
    this.authService.deconnecter().subscribe(() => this.router.navigate(['/connexion']));
  }

  /** Sur mobile, replie le menu après un clic sur un lien. */
  replierMenu(menu: HTMLElement, bouton: HTMLElement) {
    if (menu.classList.contains('show')) {
      bouton.click();
    }
  }
}