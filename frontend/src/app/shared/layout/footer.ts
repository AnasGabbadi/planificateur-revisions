import { Component, inject, signal } from '@angular/core';
import { HealthService } from '../../core/health.service';

@Component({
  selector: 'app-footer',
  templateUrl: './footer.html',
})
export class Footer {
  annee = new Date().getFullYear();
  status = signal('vérification…');

  constructor() {
    inject(HealthService)
      .check()
      .subscribe({
        next: (r) => this.status.set(r.status),
        error: () => this.status.set('injoignable'),
      });
  }
}
