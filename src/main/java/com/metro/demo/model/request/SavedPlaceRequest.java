package com.metro.demo.model.request;

import jakarta.validation.constraints.NotBlank;

public record SavedPlaceRequest (
    @NotBlank String stationId,
    String label
)
{}
