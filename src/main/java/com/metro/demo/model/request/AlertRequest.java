package com.metro.demo.model.request;

import com.metro.demo.model.enums.AlertTypeEnum;
import com.metro.demo.model.enums.LineEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AlertRequest(
        @NotNull LineEnum line,
        @NotNull AlertTypeEnum type,
        @NotBlank String stationId,
        String toStationId
) {}
