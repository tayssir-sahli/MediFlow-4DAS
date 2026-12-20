package com.mediflow.rendezvous.config;



import com.mediflow.rendezvous.messaging.ConsultationEventPublisher;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic consultationTerminee() {
        return TopicBuilder.name(ConsultationEventPublisher.TOPIC).partitions(1).replicas(1).build();
    }
}
