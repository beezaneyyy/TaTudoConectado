package com.metro.demo.model.response;

import com.metro.demo.model.enums.LineEnum;

public record AllowedResponse(
        LineEnum line,
        boolean bike,
        boolean pet
)
{}