package com.metro.demo.model;

import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("tours")
@Builder(toBuilder = true)
public record Tour(
        @Id String id,
        String name,
        String stationId,
        int walkMinutes)
{}
