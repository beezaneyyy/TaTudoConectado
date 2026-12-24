package com.metro.demo.model.response;

import com.metro.demo.model.enums.LineEnum;
import com.metro.demo.model.enums.PlaceTypeEnum;

public record SavedPlaceResponse(
        PlaceTypeEnum type,
        String label,
        String stationId,
        String stationName,
        LineEnum line
)
{}