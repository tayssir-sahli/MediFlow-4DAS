package com.mediflow.notification.mapper;

import com.mediflow.notification.dto.response.NotificationResponse;
import com.mediflow.notification.dto.response.StatistiqueResponse;
import com.mediflow.notification.model.Notification;
import com.mediflow.notification.model.Statistique;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface NotificationMapper {

    NotificationResponse toResponse(Notification notification);

    List<NotificationResponse> toResponses(List<Notification> notifications);

    StatistiqueResponse toResponse(Statistique statistique);

    List<StatistiqueResponse> toStatistiqueResponses(List<Statistique> statistiques);
}
