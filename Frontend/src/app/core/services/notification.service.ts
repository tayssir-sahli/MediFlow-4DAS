import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Compteur, MiseAJour, Notification, Statistique } from '../models/notification.models';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/notifications';

  // ---------- Notifications ----------

  getNotifications(userId: number): Observable<Notification[]> {
    return this.http.get<Notification[]>(this.baseUrl, { params: { userId } });
  }

  compterNonLues(userId: number): Observable<Compteur> {
    return this.http.get<Compteur>(`${this.baseUrl}/non-lues/count`, { params: { userId } });
  }

  marquerCommeLue(id: string): Observable<Notification> {
    return this.http.patch<Notification>(`${this.baseUrl}/${id}/lue`, null);
  }

  marquerToutesCommeLues(userId: number): Observable<MiseAJour> {
    return this.http.patch<MiseAJour>(`${this.baseUrl}/lues`, null, { params: { userId } });
  }

  supprimer(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  // ---------- Tableaux de bord ----------

  getStatistiquesAdmin(): Observable<Statistique[]> {
    return this.http.get<Statistique[]>(`${this.baseUrl}/stats/admin`);
  }

  getStatistiquesMedecin(medecinId: number): Observable<Statistique[]> {
    return this.http.get<Statistique[]>(`${this.baseUrl}/stats/medecin/${medecinId}`);
  }
}
