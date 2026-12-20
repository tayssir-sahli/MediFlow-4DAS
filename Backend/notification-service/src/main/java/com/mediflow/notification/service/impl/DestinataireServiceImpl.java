package com.mediflow.notification.service.impl;

import com.mediflow.notification.client.utilisateur.UtilisateurAdapter;
import com.mediflow.notification.client.utilisateur.dto.UtilisateurDto;
import com.mediflow.notification.dto.request.DestinataireRequest;
import com.mediflow.notification.dto.response.DestinataireResponse;
import com.mediflow.notification.exception.ResourceNotFoundException;
import com.mediflow.notification.mapper.GestionMapper;
import com.mediflow.notification.model.Destinataire;
import com.mediflow.notification.model.enums.Role;
import com.mediflow.notification.repository.DestinataireRepository;
import com.mediflow.notification.service.DestinataireService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DestinataireServiceImpl implements DestinataireService {

    private final DestinataireRepository repository;
    private final GestionMapper mapper;
    private final UtilisateurAdapter utilisateurAdapter;

    @Override
    public List<DestinataireResponse> getDestinataires(Role role) {
        List<Destinataire> destinataires = role == null
                ? repository.findAll(Sort.by("userId"))
                : repository.findByRole(role);
        return mapper.toDestinataireResponses(destinataires);
    }

    @Override
    public DestinataireResponse getDestinataire(Long userId) {
        return mapper.toResponse(trouver(userId));
    }

    @Override
    public DestinataireResponse enregistrer(Long userId, DestinataireRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(userId, request)));
    }

    @Override
    public DestinataireResponse synchroniser(Long userId) {
        UtilisateurDto utilisateur = utilisateurAdapter.getUtilisateur(userId);
        String nom = Stream.of(utilisateur.prenom(), utilisateur.nom())
                .filter(partie -> partie != null && !partie.isBlank())
                .collect(Collectors.joining(" "));
        Destinataire destinataire = Destinataire.builder()
                .userId(userId)
                .email(utilisateur.email())
                .nom(nom.isEmpty() ? utilisateur.username() : nom)
                .role(utilisateur.role() == null ? null : Role.valueOf(utilisateur.role()))
                .build();
        return mapper.toResponse(repository.save(destinataire));
    }

    @Override
    public void supprimer(Long userId) {
        repository.delete(trouver(userId));
    }

    private Destinataire trouver(Long userId) {
        return repository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Destinataire introuvable : " + userId));
    }
}
