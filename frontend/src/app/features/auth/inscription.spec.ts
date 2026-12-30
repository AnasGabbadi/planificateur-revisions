import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Inscription } from './inscription';

describe('Inscription', () => {
  let fixture: ComponentFixture<Inscription>;
  let http: HttpTestingController;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      imports: [Inscription],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(Inscription);
    http = TestBed.inject(HttpTestingController);
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  async function envoyer(email: string, motDePasse: string) {
    const page: HTMLElement = fixture.nativeElement;
    saisir(page.querySelector<HTMLInputElement>('#email')!, email);
    saisir(page.querySelector<HTMLInputElement>('#mot-de-passe')!, motDePasse);
    page.querySelector<HTMLButtonElement>('button')!.click();
    await fixture.whenStable();
  }

  function saisir(champ: HTMLInputElement, valeur: string) {
    champ.value = valeur;
    champ.dispatchEvent(new Event('input'));
  }

  function texte(): string {
    return fixture.nativeElement.textContent;
  }

  it("affiche les erreurs de validation sans appeler l'API", async () => {
    await envoyer('pas-un-email', '1234567');

    expect(texte()).toContain('L’adresse e-mail n’est pas valide.');
    expect(texte()).toContain('Le mot de passe doit contenir au moins 8 caractères.');
  });

  it('confirme la création du compte', async () => {
    await envoyer('etudiant@example.com', 'motdepasse123');

    const requete = http.expectOne((r) => r.url.endsWith('/auth/register'));
    expect(requete.request.method).toBe('POST');
    expect(requete.request.body).toEqual({
      email: 'etudiant@example.com',
      motDePasse: 'motdepasse123',
    });
    requete.flush({ id: 1, email: 'etudiant@example.com' }, { status: 201, statusText: 'Created' });
    await fixture.whenStable();

    expect(texte()).toContain('Le compte etudiant@example.com a été créé.');
  });

  it("signale que l'e-mail est déjà utilisé", async () => {
    await envoyer('etudiant@example.com', 'motdepasse123');

    http
      .expectOne((r) => r.url.endsWith('/auth/register'))
      .flush({ message: 'conflit' }, { status: 409, statusText: 'Conflict' });
    await fixture.whenStable();

    expect(texte()).toContain('Cette adresse e-mail est déjà utilisée.');
  });
});
