package com.metro.demo.model;

import com.metro.demo.model.enums.LineEnum;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document("ratings")
@Builder(toBuilder = true)
public record Rating(
        @Id String id,
        String userId,
        LineEnum line,
        int accessibility,
        int conservation,
        int seats,
        Instant ratedAt
)
{}
