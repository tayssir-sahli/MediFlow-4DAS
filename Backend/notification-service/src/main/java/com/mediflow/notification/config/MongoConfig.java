package com.mediflow.notification.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/** Active @CreatedDate : la date d'envoi des notifications est remplie automatiquement. */
@Configuration
@EnableMongoAuditing
public class MongoConfig {
}
