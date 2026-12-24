package com.metro.demo.model.request;

import com.metro.demo.model.enums.CarLoadEnum;
import com.metro.demo.model.enums.LineEnum;

public record CarReportRequest (
        LineEnum line,
        String stationId,
        int car,
        CarLoadEnum load
)
{}
