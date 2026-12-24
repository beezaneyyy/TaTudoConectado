package com.metro.demo.model.request;

public record PositionRequest(
        Double latitude,
        Double longitude,
        Double accuracy,
        String stationId
)
{}
