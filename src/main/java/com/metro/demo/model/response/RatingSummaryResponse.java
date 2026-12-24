package com.metro.demo.model.response;

import com.metro.demo.model.enums.LineEnum;

public record RatingSummaryResponse(
        LineEnum line,
        double accessibility,
        double conservation,
        double seats,
        int count
)
{}
