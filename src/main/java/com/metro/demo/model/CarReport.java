package com.metro.demo.model;

import com.metro.demo.model.enums.CarLoadEnum;
import com.metro.demo.model.enums.LineEnum;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Builder(toBuilder = true)
@Document("car_reports")
public record CarReport (
        @Id String id,
        String userId,
        LineEnum line,
        String stationId,
        int car,
        CarLoadEnum load,
        Instant reportedAt
)
{}
