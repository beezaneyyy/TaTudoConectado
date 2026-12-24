package com.metro.demo.model;

import com.metro.demo.model.enums.AlertTypeEnum;
import com.metro.demo.model.enums.LineEnum;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Set;

@Document("alerts")
@Builder(toBuilder = true)
public record Alert (
    @Id String id,
    LineEnum line,
    AlertTypeEnum type,
    String stationId,
    String toStationId,
    Set<String> confirmedBy,
    Set<String> deniedBy,
    Instant createdAt,
    Instant lastConfirmedAt,
    boolean active
)
{}
