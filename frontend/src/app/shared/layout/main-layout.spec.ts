import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { MainLayout } from './main-layout';

describe('MainLayout', () => {
  let fixture: ComponentFixture<MainLayout>;
  let page: HTMLElement;
  let http: HttpTestingController;

  beforeEach(async () => {
    TestBed.configureTestingModule({
      imports: [MainLayout],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    fixture = TestBed.createComponent(MainLayout);
    page = fixture.nativeElement;
    http = TestBed.inject(HttpTestingController);
    await fixture.whenStable();
  });

  it('assemble la navbar, la page courante et le footer', () => {
    expect(page.querySelector('app-navbar')).toBeTruthy();
    expect(page.querySelector('main router-outlet')).toBeTruthy();
    expect(page.querySelector('app-footer')).toBeTruthy();
  });

  it('grise les liens vers les pages qui n’existent pas encore', () => {
    const desactives = [...page.querySelectorAll('.nav-link.disabled')].map((l) => l.textContent);

    expect(desactives).toEqual(['Mes examens', 'Planning', 'Progression']);
    expect(page.querySelector('a[href="/inscription"]')).toBeTruthy();
  });

  it('affiche un badge vert quand le backend répond', async () => {
    http.expectOne((r) => r.url.endsWith('/health')).flush({ status: 'UP' });
    await fixture.whenStable();

    expect(page.querySelector('.badge.text-bg-success')?.textContent).toBe('Backend : UP');
  });

  it('affiche un badge rouge quand le backend est injoignable', async () => {
    http.expectOne((r) => r.url.endsWith('/health')).error(new ProgressEvent('error'));
    await fixture.whenStable();

    expect(page.querySelector('.badge.text-bg-danger')?.textContent).toBe('Backend : injoignable');
  });
});
