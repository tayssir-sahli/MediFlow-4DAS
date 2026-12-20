package com.mediflow.notification.model;

import com.mediflow.notification.model.enums.Canal;
import com.mediflow.notification.model.enums.TypeNotification;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/** Message envoyé à un utilisateur. Index sur (userId, dateEnvoi) pour lire vite ses notifications. */
@Document(collection = "notifications")
@CompoundIndex(name = "user_date_idx", def = "{'userId': 1, 'dateEnvoi': -1}")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    private String id;

    private Long userId;

    private TypeNotification type;

    private String titre;

    private String message;

    private Canal canal;

    private boolean lue;

    @CreatedDate
    private LocalDateTime dateEnvoi;

    @Indexed
    private String reference;
}
