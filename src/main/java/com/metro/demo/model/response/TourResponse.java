package com.metro.demo.model.response;

import com.metro.demo.model.enums.LineEnum;

public record TourResponse(
        String id,
        String name,
        String stationId,
        String stationName,
        LineEnum line,
        int walkMinutes
)
{}
