# notification-service — MediFlow

Microservice **Notifications & Dashboard** (responsable : Mohamed Ali Ben Lagha).

- Écoute les événements Kafka des autres services et les transforme en notifications (communication **asynchrone**).
- Envoie chaque notification dans l'application (WebSocket, en temps réel) et par email.
- Envoie un rappel la veille de chaque rendez-vous (tous les jours à 18h).
- Calcule les statistiques des tableaux de bord (administrateur et médecin).
- Interroge le service Utilisateurs par **OpenFeign** (communication **synchrone**, via Eureka).
- Sécurisable par **Keycloak** (jetons JWT), désactivé par défaut pour la démo Swagger.

| | |
|---|---|
| Port | 8087 |
| Nom Eureka | `notification-service` |
| Base | MongoDB `notification_db` |
| Swagger (direct) | http://localhost:8087/swagger-ui.html |
| Swagger (Gateway) | http://localhost:9090/swagger-ui.html → « notification-service » |
| Via la Gateway | http://localhost:9090/api/notifications_service/... |
| WebSocket | `ws://localhost:8087/ws`, destination `/topic/notifications/{userId}` |

## Lancer le service

Ordre : MongoDB (27017) + Kafka (9092) → Eureka (8761) → Gateway (9090) → notification-service.

```bash
cd Backend/notification-service
mvn spring-boot:run
```

Le service crée lui-même les 9 topics Kafka au démarrage : les autres services peuvent publier tout de suite.

### Kafka, MongoDB et MailHog avec Docker

À la racine du projet : `docker compose up -d` (voir `docker-compose.yml`).

### Kafka installé sous Windows (sans Docker)

```bat
set KAFKA_HEAP_OPTS=-Xmx1G -Xms1G
C:\kafka\bin\windows\kafka-server-start.bat C:\kafka\config\kraft\server.properties
```

- `KAFKA_HEAP_OPTS` évite l'erreur « 'wmic' n'est pas reconnu » (wmic n'existe plus sur Windows 11).
- Si Kafka s'arrête avec « all log dirs in C:\kafka\kraft-logs have failed » / « fichier utilisé par un autre
  processus » : c'est un bug connu de Kafka sous Windows. Arrêter Kafka, vider `C:\kafka\kraft-logs`, puis
  reformater : `kafka-storage.bat random-uuid` puis
  `kafka-storage.bat format -t <uuid> -c C:\kafka\config\kraft\server.properties`.

Pour envoyer de vrais emails de test, lancer MailHog (SMTP sur 1025, interface sur http://localhost:8025)
puis mettre `mediflow.mail.enabled: true` dans `application.yml`.

## API REST

Tous les chemins commencent par `/notifications_service` (via la Gateway : `/api/notifications_service`).

| Méthode | Endpoint | Fonction | Codes |
|---|---|---|---|
| GET | `/notifications?userId=` | Lister les notifications d'un utilisateur | 200, 400 |
| GET | `/notifications/non-lues/count?userId=` | Compter les notifications non lues | 200, 400 |
| PATCH | `/notifications/{id}/lue` | Marquer une notification comme lue | 200, 404 |
| PATCH | `/notifications/lues?userId=` | Tout marquer comme lu | 200, 400 |
| DELETE | `/notifications/{id}` | Supprimer une notification | 204, 404 |
| GET | `/notifications/stats/admin` | Statistiques globales (ADMIN) | 200 |
| GET | `/notifications/stats/medecin/{id}` | Statistiques d'un médecin (MEDECIN) | 200, 400 |
| GET/PUT/DELETE | `/destinataires/{userId}` | Copie locale email / nom / rôle | 200, 204, 400, 404 |
| POST | `/destinataires/{userId}/synchroniser` | **Feign** : recopie l'utilisateur depuis user-service | 200, 401, 404, 503 |
| POST | `/evenements/{topic}` | **Kafka** : publie un événement (démo, tests) | 202, 400, 503 |
| GET | `/rappels`, `/statistiques`, `/evenements-traites` | Consultation (voir Swagger) | 200 |

### Démo Kafka depuis Swagger

1. `POST /notifications_service/evenements/rdv.cree` avec
   `{"rdvId": 42, "patientId": 12, "medecinId": 5, "dateHeure": "2026-12-20T10:30:00"}` → 202 (topic, offset).
2. Le listener consomme l'événement aussitôt.
3. `GET /notifications_service/notifications?userId=12` → la notification « Rendez-vous confirmé » est là.

### Démo Feign depuis Swagger

`POST /notifications_service/destinataires/12/synchroniser` : appelle `GET /users/12` sur `user-service`
(trouvé par son nom Eureka, sans URL écrite en dur), avec 3 tentatives (Retry) et un circuit breaker
(Resilience4j). user-service étant protégé par Keycloak, le jeton reçu est relayé (`Authorization`).
user-service arrêté → 503 ; état du circuit : http://localhost:8087/actuator/circuitbreakers.

## Sécurité Keycloak

`mediflow.securite.enabled: false` par défaut. À `true` (Keycloak sur 8180, realm `mediflow`, comme user-service) :
jeton JWT obligatoire, `stats/admin`, `/statistiques`, `/evenements-traites` et `/evenements` réservés à ADMIN,
`stats/medecin` à MEDECIN et ADMIN. Swagger, `/v3/api-docs`, `/ws` et `/actuator/health` restent publics.
Dans Swagger : bouton « Authorize », coller le jeton.

## Événements consommés (JSON) — pour les autres équipes

Publier ces messages, en JSON, sur ces topics :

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

Règles : les identifiants sont des nombres, `role` vaut `PATIENT`, `MEDECIN`, `PHARMACIEN` ou `ADMIN`,
les dates sont au format ISO (`2026-12-03T10:30:00`). Les champs en plus sont ignorés.
Chaque événement n'est traité qu'une fois (collection `evenements_traites`), même s'il est reçu deux fois.

### Publier depuis votre microservice (Spring Boot)

`pom.xml` :

```xml
<dependency>
    <groupId>org.springframework.kafka</groupId>
    <artifactId>spring-kafka</artifactId>
</dependency>
```

`application.properties` :

```properties
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer
spring.kafka.producer.properties.spring.json.add.type.headers=false
```

Code (exemple Rendez-vous) :

```java
public record RdvCreeEvent(Long rdvId, Long patientId, Long medecinId, LocalDateTime dateHeure) {}

@Service
@RequiredArgsConstructor
public class RendezVousServiceImpl {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public RendezVousResponse creer(RendezVousRequest request) {
        RendezVous rdv = repository.save(...);
        kafkaTemplate.send("rdv.cree", new RdvCreeEvent(rdv.getId(), rdv.getPatientId(),
                rdv.getMedecinId(), rdv.getDateHeure()));
        return mapper.toResponse(rdv);
    }
}
```

Tester sans les autres services, avec le client Kafka en ligne de commande :

```bash
kafka-console-producer --bootstrap-server localhost:9092 --topic ordonnance.emise
> {"ordonnanceId": 101, "code": "ORD-7F3K", "patientId": 12, "medecinId": 5}
```

## Collections MongoDB

`notifications`, `rappels_planifies`, `statistiques`, `destinataires` (copie locale de l'email et du rôle,
reçue avec `user.registered` ou synchronisée par Feign) et `evenements_traites`.
