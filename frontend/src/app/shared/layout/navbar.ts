import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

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
  liens: LienNavigation[] = [
    { libelle: 'Accueil', route: '/', disponible: true },
    { libelle: 'Mes examens', route: '/examens', disponible: false },
    { libelle: 'Planning', route: '/planning', disponible: false },
    { libelle: 'Progression', route: '/progression', disponible: false },
  ];

  /** Sur mobile, replie le menu après un clic sur un lien. */
  replierMenu(menu: HTMLElement, bouton: HTMLElement) {
    if (menu.classList.contains('show')) {
      bouton.click();
    }
  }
}
