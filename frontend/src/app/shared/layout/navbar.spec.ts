import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Navbar } from './navbar';

describe('Navbar', () => {
  let fixture: ComponentFixture<Navbar>;
  let page: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      imports: [Navbar],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(Navbar);
    page = fixture.nativeElement;
    await fixture.whenStable();
  });

  function trouver<T extends HTMLElement>(selecteur: string, texte: string): T | undefined {
    return [...page.querySelectorAll<T>(selecteur)].find((e) => e.textContent?.trim() === texte);
  }

  it("affiche le nom de l'application", () => {
    expect(page.querySelector('.navbar-brand')?.textContent).toContain(
      'Planificateur de révisions',
    );
  });

  it("envoie « Créer un compte » vers la page d'inscription", () => {
    expect(trouver('a', 'Créer un compte')?.getAttribute('href')).toBe('/inscription');
  });

  it('envoie « Se connecter » vers la page de connexion', () => {
    expect(trouver('a', 'Se connecter')?.getAttribute('href')).toBe('/connexion');
  });
});