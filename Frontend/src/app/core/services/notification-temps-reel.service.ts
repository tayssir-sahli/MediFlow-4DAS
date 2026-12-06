import { Injectable, OnDestroy, signal } from '@angular/core';
import { Client } from '@stomp/stompjs';
import { Observable, Subject } from 'rxjs';
import { Notification } from '../models/notification.models';

/**
 * Notifications en temps réel : connexion STOMP sur /ws (WebSocket du notification-service)
 * et abonnement à /topic/notifications/{userId}.
 */
@Injectable({ providedIn: 'root' })
export class NotificationTempsReelService implements OnDestroy {
  private client: Client | null = null;
  private readonly recues = new Subject<Notification>();

  /** Vrai quand la connexion WebSocket est établie */
  readonly connecte = signal(false);

  /** Flux des notifications reçues en direct */
  readonly notifications$: Observable<Notification> = this.recues.asObservable();

  connecter(userId: number): void {
    this.deconnecter();
    const protocole = window.location.protocol === 'https:' ? 'wss' : 'ws';

    this.client = new Client({
      brokerURL: `${protocole}://${window.location.host}/ws`,
      reconnectDelay: 5000, // nouvelle tentative toutes les 5 s si le service est arrêté
      onConnect: () => {
        this.connecte.set(true);
        this.client?.subscribe(`/topic/notifications/${userId}`, message =>
          this.recues.next(JSON.parse(message.body) as Notification),
        );
      },
      onWebSocketClose: () => this.connecte.set(false),
    });
    this.client.activate();
  }

  deconnecter(): void {
    void this.client?.deactivate();
    this.client = null;
    this.connecte.set(false);
  }

  ngOnDestroy(): void {
    this.deconnecter();
  }
}
