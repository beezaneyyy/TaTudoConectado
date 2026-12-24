package com.metro.demo.model.mapper;

import com.metro.demo.model.Alert;
import com.metro.demo.model.request.AlertRequest;
import com.metro.demo.model.response.AlertResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

@Component
public class AlertMapper {

    public AlertResponse toResponse(Alert alert, Map<String, String> names) {
        return new AlertResponse(
                alert.id(),
                alert.line(),
                alert.type(),
                alert.stationId(),
                names.get(alert.stationId()),
                alert.toStationId(),
                names.get(alert.toStationId()),
                alert.confirmedBy().size(),
                alert.lastConfirmedAt(),
                alert.active());
    }
}
