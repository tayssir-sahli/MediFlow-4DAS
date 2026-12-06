import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { CLASSE_TYPE_NOTIFICATION, LIBELLE_TYPE_NOTIFICATION } from '../../core/models/libelles';
import { Notification } from '../../core/models/notification.models';
import { NotificationTempsReelService } from '../../core/services/notification-temps-reel.service';
import { NotificationService } from '../../core/services/notification.service';
import { messageErreur } from '../../core/utils/message-erreur';

@Component({
  selector: 'app-notifications',
  imports: [RouterLink, DatePipe],
  templateUrl: './notifications.html',
  styleUrl: './notifications.scss',
})
export class Notifications implements OnInit {
  private readonly service = inject(NotificationService);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly tempsReel = inject(NotificationTempsReelService);

  /** Provisoire : plus tard, ce sera l'utilisateur connecté (jeton Keycloak) */
  protected readonly userId = 12;

  protected readonly notifications = signal<Notification[]>([]);
  protected readonly erreur = signal<string | null>(null);
  protected readonly chargement = signal(true);

  /** Le chiffre de la cloche, recalculé à chaque changement de la liste */
  protected readonly nonLues = computed(() => this.notifications().filter(n => !n.lue).length);

  protected readonly libelleType = LIBELLE_TYPE_NOTIFICATION;
  protected readonly classeType = CLASSE_TYPE_NOTIFICATION;

  ngOnInit(): void {
    this.service.getNotifications(this.userId).subscribe({
      next: notifications => {
        this.notifications.set(notifications);
        this.chargement.set(false);
      },
      error: (err: HttpErrorResponse) => this.afficherErreur(err),
    });

    // Une nouvelle notification arrive en direct : on l'ajoute en haut de la liste
    this.tempsReel.connecter(this.userId);
    this.tempsReel.notifications$
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(notification => this.notifications.update(liste => [notification, ...liste]));
    this.destroyRef.onDestroy(() => this.tempsReel.deconnecter());
  }

  protected marquerCommeLue(notification: Notification): void {
    this.service.marquerCommeLue(notification.id).subscribe({
      next: modifiee => this.remplacer(modifiee),
      error: (err: HttpErrorResponse) => this.afficherErreur(err),
    });
  }

  protected toutMarquerCommeLu(): void {
    this.service.marquerToutesCommeLues(this.userId).subscribe({
      next: () => this.notifications.update(liste => liste.map(n => ({ ...n, lue: true }))),
      error: (err: HttpErrorResponse) => this.afficherErreur(err),
    });
  }

  protected supprimer(notification: Notification): void {
    this.service.supprimer(notification.id).subscribe({
      next: () => this.notifications.update(liste => liste.filter(n => n.id !== notification.id)),
      error: (err: HttpErrorResponse) => this.afficherErreur(err),
    });
  }

  private remplacer(modifiee: Notification): void {
    this.notifications.update(liste => liste.map(n => (n.id === modifiee.id ? modifiee : n)));
  }

  private afficherErreur(err: HttpErrorResponse): void {
    this.erreur.set(messageErreur(err, 'Notifications'));
    this.chargement.set(false);
  }
}
