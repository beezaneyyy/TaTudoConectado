package com.metro.demo.model.response;

import com.metro.demo.model.enums.LineEnum;

import java.util.List;

public record CarsResponse(
        LineEnum line,
        String stationId,
        List<CarStatusResponse> cars
)
{}
