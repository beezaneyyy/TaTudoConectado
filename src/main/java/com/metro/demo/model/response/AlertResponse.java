package com.metro.demo.model.response;

import com.metro.demo.model.enums.AlertTypeEnum;
import com.metro.demo.model.enums.LineEnum;

import java.time.Instant;

public record AlertResponse(
        String id,
        LineEnum line,
        AlertTypeEnum type,
        String stationId,
        String stationName,
        String toStationId,
        String toStationName,
        int confirmations,
        Instant lastConfirmedAt,
        boolean active
)
{}