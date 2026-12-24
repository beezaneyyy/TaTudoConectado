package com.metro.demo.model.request;

import com.metro.demo.model.enums.LineEnum;

public record RatingRequest(
        LineEnum line,
        int accessibility,
        int conservation,
        int seats
)
{}
