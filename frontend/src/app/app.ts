import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { HealthService } from './core/health.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  template: `
    <h1>Planificateur de révisions</h1>
    <p>Backend : {{ status() }}</p>
    <router-outlet />
  `
})
export class App {
  status = signal('vérification…');

  constructor() {
    inject(HealthService).check().subscribe({
      next: r => this.status.set(r.status),
      error: () => this.status.set('injoignable')
    });
  }
}
