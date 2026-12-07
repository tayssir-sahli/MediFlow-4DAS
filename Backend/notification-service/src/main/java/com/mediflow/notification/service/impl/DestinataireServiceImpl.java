package com.mediflow.notification.service.impl;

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

@Service
@RequiredArgsConstructor
public class DestinataireServiceImpl implements DestinataireService {

    private final DestinataireRepository repository;
    private final GestionMapper mapper;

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
    public void supprimer(Long userId) {
        repository.delete(trouver(userId));
    }

    private Destinataire trouver(Long userId) {
        return repository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Destinataire introuvable : " + userId));
    }
}
