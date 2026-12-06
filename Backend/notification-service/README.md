# notification-service — MediFlow

Microservice **Notifications & Dashboard** (responsable : Mohamed Ali Ben Lagha).

- Écoute les événements Kafka des autres services et les transforme en notifications.
- Envoie chaque notification dans l'application (WebSocket, en temps réel) et par email.
- Envoie un rappel la veille de chaque rendez-vous (tous les jours à 18h).
- Calcule les statistiques des tableaux de bord (administrateur et médecin).

| | |
|---|---|
| Port | 8086 |
| Base | MongoDB `notification_db` |
| Swagger | http://localhost:8086/swagger-ui.html |
| Via la Gateway | http://localhost:9090/api/notifications/... |
| WebSocket | `ws://localhost:8086/ws`, destination `/topic/notifications/{userId}` |

## Lancer le service

Prérequis : Eureka (8761) et MongoDB (27017) démarrés. Kafka (9092) est nécessaire pour recevoir les événements,
mais le service démarre sans lui (il réessaie de se connecter).

```bash
cd Backend/notification-service
mvn spring-boot:run
```

Pour envoyer de vrais emails de test, lancer MailHog (SMTP sur 1025, interface sur http://localhost:8025)
puis mettre `mediflow.mail.enabled: true` dans `application.yml`.

## API REST

| Méthode | Endpoint | Fonction | Codes |
|---|---|---|---|
| GET | `/notifications?userId=` | Lister les notifications d'un utilisateur | 200, 400 |
| GET | `/notifications/non-lues/count?userId=` | Compter les notifications non lues | 200, 400 |
| PATCH | `/notifications/{id}/lue` | Marquer une notification comme lue | 200, 404 |
| PATCH | `/notifications/lues?userId=` | Tout marquer comme lu | 200, 400 |
| DELETE | `/notifications/{id}` | Supprimer une notification | 204, 404 |
| GET | `/notifications/stats/admin` | Statistiques globales (ADMIN) | 200 |
| GET | `/notifications/stats/medecin/{id}` | Statistiques d'un médecin (MEDECIN) | 200, 400 |

## Événements consommés (JSON)

Les autres services doivent publier ces messages, en JSON, sur ces topics :

| Topic | Publié par | Contenu attendu |
|---|---|---|
| `user.registered` | Utilisateurs | `{ "userId": 12, "email": "sara@mail.com", "nom": "Sara", "role": "PATIENT" }` |
| `rdv.cree` | Rendez-vous | `{ "rdvId": 42, "patientId": 12, "medecinId": 5, "dateHeure": "2026-12-03T10:30:00" }` |
| `rdv.annule` | Rendez-vous | idem + `"annulePar": 5, "motif": "Médecin absent"` |
| `consultation.terminee` | Rendez-vous | `{ "rdvId": 42, "patientId": 12, "medecinId": 5 }` |
| `ordonnance.emise` | Ordonnances | `{ "ordonnanceId": 101, "code": "ORD-7F3K", "patientId": 12, "medecinId": 5 }` |
| `medicament.delivre` | Pharmacie & Stock | `{ "delivranceId": 7, "codeOrdonnance": "ORD-7F3K", "patientId": 12, "pharmacieId": 3 }` |
| `stock.faible` | Pharmacie & Stock | `{ "stockId": 7, "pharmacieId": 3, "pharmacienId": 30, "medicament": "Doliprane 500", "quantite": 4, "seuilMinimum": 10 }` |
| `facture.creee` | Facturation | `{ "factureId": 9, "numero": "F-2026-0009", "patientId": 12, "montant": 60.000 }` |
| `paiement.confirme` | Facturation | idem |

Chaque événement n'est traité qu'une fois (collection `evenements_traites`), même s'il est reçu deux fois.

Tester sans les autres services, avec le client Kafka en ligne de commande :

```bash
kafka-console-producer --bootstrap-server localhost:9092 --topic ordonnance.emise
> {"ordonnanceId": 101, "code": "ORD-7F3K", "patientId": 12, "medecinId": 5}
```

## Collections MongoDB

`notifications`, `rappels_planifies`, `statistiques`, `destinataires` (copie locale de l'email et du rôle,
reçue avec `user.registered`) et `evenements_traites`.
