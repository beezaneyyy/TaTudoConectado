package com.metro.demo.model;

import com.metro.demo.model.enums.PlaceTypeEnum;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("places")
@Builder(toBuilder = true)
public record SavedPlace (
    @Id String id,
    String userId,
    PlaceTypeEnum type,
    String label,
    String stationId,
    Instant savedAt
)
{}
