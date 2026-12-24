package com.metro.demo.model.response;

import com.metro.demo.model.Route;

public record TripOptionResponse(
        String fromStationId,
        int walkToStation,
        Route route,
        int walkFromStation,
        int totalMinutes
) {}