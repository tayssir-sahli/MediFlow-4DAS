package com.mediflow.notification.scheduler;

import com.mediflow.notification.service.RappelService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/** Chaque jour (18h par défaut), envoie le rappel des rendez-vous du lendemain. */
@Component
@RequiredArgsConstructor
public class RappelScheduler {

    private final RappelService rappelService;
    private final Clock clock;

    @Scheduled(cron = "${mediflow.rappels.cron:0 0 18 * * *}")
    public void envoyerRappels() {
        rappelService.envoyerRappelsDuLendemain(LocalDate.now(clock));
    }
}
