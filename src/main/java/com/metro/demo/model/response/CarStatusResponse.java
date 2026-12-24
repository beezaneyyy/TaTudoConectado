package com.metro.demo.model.response;

import com.metro.demo.model.enums.CarLoadEnum;

public record CarStatusResponse(
        int car,
        CarLoadEnum load,
        int votes
)
{}