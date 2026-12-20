package tn.esprit.mediflow.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@ConditionalOnProperty(name = "mediflow.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class OrdonnanceEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(OrdonnanceEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topic;

    public OrdonnanceEventPublisher(KafkaTemplate<String, String> kafkaTemplate,
                                    @Value("${mediflow.kafka.topic.ordonnance-emise:ordonnance.emise}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrdonnanceEmise(OrdonnanceEmiseEvent event) {
        // Nombres et code alphanumérique : aucun échappement JSON nécessaire
        String message = String.format(
                "{\"type\":\"ordonnance.emise\",\"payload\":{\"ordonnanceId\":%d,\"code\":\"%s\",\"patientId\":%d,\"medecinId\":%d}}",
                event.idOrdonnance(), event.code(), event.patientId(), event.medecinId());
        try {
            // Clé = id de l'ordonnance : les messages d'une même ordonnance restent dans l'ordre
            kafkaTemplate.send(topic, String.valueOf(event.idOrdonnance()), message)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Échec de publication de {} pour l'ordonnance {}", topic, event.idOrdonnance(), ex);
                        } else {
                            log.info("Événement publié sur {} : ordonnance {} (partition {}, offset {})",
                                    topic, event.idOrdonnance(),
                                    result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception e) {
            log.error("Impossible de publier l'événement ordonnance.emise (ordonnance {})", event.idOrdonnance(), e);
        }
    }
}