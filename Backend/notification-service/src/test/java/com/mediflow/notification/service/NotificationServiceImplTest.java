package com.mediflow.notification.service;

import com.mediflow.notification.dto.response.MiseAJourResponse;
import com.mediflow.notification.dto.response.NotificationResponse;
import com.mediflow.notification.exception.ResourceNotFoundException;
import com.mediflow.notification.mapper.NotificationMapper;
import com.mediflow.notification.mapper.NotificationMapperImpl;
import com.mediflow.notification.model.Notification;
import com.mediflow.notification.model.enums.Canal;
import com.mediflow.notification.model.enums.TypeNotification;
import com.mediflow.notification.repository.NotificationRepository;
import com.mediflow.notification.service.impl.NotificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository repository;

    private final NotificationMapper mapper = new NotificationMapperImpl();

    private NotificationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new NotificationServiceImpl(repository, mapper);
    }

    private static Notification notification(String id, Canal canal, boolean lue) {
        return Notification.builder().id(id).userId(12L).type(TypeNotification.ORDONNANCE_EMISE)
                .titre("Nouvelle ordonnance").message("Votre ordonnance ORD-7F3K est disponible.")
                .canal(canal).lue(lue).build();
    }

    @Test
    void getNotifications_neRenvoieQueLesNotificationsDeLApplication() {
        when(repository.findByUserIdOrderByDateEnvoiDesc(12L)).thenReturn(List.of(
                notification("a", Canal.APP, false), notification("b", Canal.EMAIL, true)));

        List<NotificationResponse> resultat = service.getNotifications(12L);

        assertEquals(1, resultat.size());
        assertEquals("a", resultat.get(0).id());
    }

    @Test
    void marquerCommeLue_enregistreLaNotification() {
        when(repository.findById("a")).thenReturn(Optional.of(notification("a", Canal.APP, false)));
        when(repository.save(any(Notification.class))).thenAnswer(i -> i.getArgument(0));

        NotificationResponse resultat = service.marquerCommeLue("a");

        assertTrue(resultat.lue());
    }

    @Test
    void marquerCommeLue_dejaLue_nEcritRien() {
        when(repository.findById("a")).thenReturn(Optional.of(notification("a", Canal.APP, true)));

        service.marquerCommeLue("a");

        verify(repository, never()).save(any());
    }

    @Test
    void marquerCommeLue_inconnue_leveResourceNotFound() {
        when(repository.findById("x")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.marquerCommeLue("x"));
    }

    @Test
    void marquerToutesCommeLues_renvoieLeNombreModifie() {
        List<Notification> nonLues = new ArrayList<>(List.of(
                notification("a", Canal.APP, false), notification("b", Canal.APP, false)));
        when(repository.findByUserIdAndLueFalse(12L)).thenReturn(nonLues);

        MiseAJourResponse resultat = service.marquerToutesCommeLues(12L);

        assertEquals(2, resultat.modifiees());
        assertTrue(nonLues.stream().allMatch(Notification::isLue));
    }
}
