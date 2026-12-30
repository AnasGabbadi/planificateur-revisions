import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Accueil } from './accueil';

describe('Accueil', () => {
  let fixture: ComponentFixture<Accueil>;
  let page: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({ imports: [Accueil], providers: [provideRouter([])] });
    fixture = TestBed.createComponent(Accueil);
    page = fixture.nativeElement;
    await fixture.whenStable();
  });

  it('affiche le titre', () => {
    expect(page.querySelector('h1')?.textContent).toBe('Organisez vos révisions');
  });

  it('propose de créer un compte', () => {
    const bouton = page.querySelector('a.btn');

    expect(bouton?.textContent).toBe('Créer un compte');
    expect(bouton?.getAttribute('href')).toBe('/inscription');
  });
});
