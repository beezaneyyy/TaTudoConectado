package com.metro.demo.model.request;

import jakarta.validation.constraints.NotBlank;

public record TripRequest(
        @NotBlank String fromStationId,
        @NotBlank String toStationId
)
{}
