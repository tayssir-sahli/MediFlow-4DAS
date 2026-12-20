package com.mediflow.notification.service;

import com.mediflow.notification.client.utilisateur.UtilisateurAdapter;
import com.mediflow.notification.client.utilisateur.dto.UtilisateurDto;
import com.mediflow.notification.dto.request.DestinataireRequest;
import com.mediflow.notification.exception.ServiceIndisponibleException;
import com.mediflow.notification.dto.response.DestinataireResponse;
import com.mediflow.notification.exception.ResourceNotFoundException;
import com.mediflow.notification.mapper.GestionMapper;
import com.mediflow.notification.mapper.GestionMapperImpl;
import com.mediflow.notification.model.Destinataire;
import com.mediflow.notification.model.enums.Role;
import com.mediflow.notification.repository.DestinataireRepository;
import com.mediflow.notification.service.impl.DestinataireServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DestinataireServiceImplTest {

    @Mock
    private DestinataireRepository repository;

    @Mock
    private UtilisateurAdapter utilisateurAdapter;

    private final GestionMapper mapper = new GestionMapperImpl();

    private DestinataireServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new DestinataireServiceImpl(repository, mapper, utilisateurAdapter);
    }

    @Test
    void getDestinataires_parRole_interrogeLeRepositoryParRole() {
        when(repository.findByRole(Role.MEDECIN)).thenReturn(List.of(
                Destinataire.builder().userId(5L).email("medecin5@mediflow.tn").nom("Dr Trabelsi").role(Role.MEDECIN).build()));

        List<DestinataireResponse> resultat = service.getDestinataires(Role.MEDECIN);

        assertEquals(1, resultat.size());
        assertEquals("medecin5@mediflow.tn", resultat.get(0).email());
    }

    @Test
    void enregistrer_utiliseLIdentifiantDuChemin() {
        when(repository.save(any(Destinataire.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DestinataireResponse resultat = service.enregistrer(12L,
                new DestinataireRequest("patient12@mediflow.tn", "Sami Ben Ali", Role.PATIENT));

        assertEquals(12L, resultat.userId());
        assertEquals(Role.PATIENT, resultat.role());
    }

    @Test
    void supprimer_inconnu_leveResourceNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.supprimer(99L));
        verify(repository, never()).delete(any());
    }

    @Test
    void synchroniser_copieLesDonneesDuServiceUtilisateurs() {
        when(utilisateurAdapter.getUtilisateur(12L)).thenReturn(
                new UtilisateurDto(12L, "sami", "patient12@mediflow.tn", "Ben Ali", "Sami", "PATIENT", true));
        when(repository.save(any(Destinataire.class))).thenAnswer(invocation -> invocation.getArgument(0));

        DestinataireResponse resultat = service.synchroniser(12L);

        assertEquals(12L, resultat.userId());
        assertEquals("patient12@mediflow.tn", resultat.email());
        assertEquals("Sami Ben Ali", resultat.nom());
        assertEquals(Role.PATIENT, resultat.role());
    }

    @Test
    void synchroniser_serviceIndisponible_neModifieRien() {
        when(utilisateurAdapter.getUtilisateur(12L))
                .thenThrow(new ServiceIndisponibleException("Le service Utilisateurs est indisponible", null));

        assertThrows(ServiceIndisponibleException.class, () -> service.synchroniser(12L));
        verify(repository, never()).save(any());
    }
}
