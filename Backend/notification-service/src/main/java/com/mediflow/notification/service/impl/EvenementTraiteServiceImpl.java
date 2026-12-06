package com.mediflow.notification.service.impl;

import com.mediflow.notification.dto.response.EvenementTraiteResponse;
import com.mediflow.notification.mapper.GestionMapper;
import com.mediflow.notification.repository.EvenementTraiteRepository;
import com.mediflow.notification.service.EvenementTraiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EvenementTraiteServiceImpl implements EvenementTraiteService {

    private final EvenementTraiteRepository repository;
    private final GestionMapper mapper;

    @Override
    public List<EvenementTraiteResponse> getEvenementsTraites() {
        return mapper.toEvenementResponses(repository.findAll(Sort.by(Sort.Direction.DESC, "dateTraitement")));
    }
}
