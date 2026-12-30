import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';

export interface InscriptionRequest {
  email: string;
  motDePasse: string;
}

export interface Utilisateur {
  id: number;
  email: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);

  inscrire(demande: InscriptionRequest) {
    return this.http.post<Utilisateur>(`${environment.apiUrl}/auth/register`, demande);
  }
}
