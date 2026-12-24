package com.metro.demo.model.response;

import com.metro.demo.model.enums.LineEnum;

import java.time.Instant;

public record RatingResponse (
        LineEnum line,
        int accessibility,
        int conservation,
        int seats,
        Instant ratedAt
)
{}
