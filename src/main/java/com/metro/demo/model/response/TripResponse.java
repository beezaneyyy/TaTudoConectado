package com.metro.demo.model.response;

import com.metro.demo.model.enums.PositionSourceEnum;
import com.metro.demo.model.enums.TripStatusEnum;

import java.time.Instant;
import java.util.List;

public record TripResponse(
        String id,
        TripStatusEnum status,
        List<String> path,
        List<Integer> legMinutes,
        String anchorStationId,
        Instant anchorAt,
        String estimatedStationId,
        int remainingMinutes,
        Instant eta,
        int delay,
        PositionSourceEnum source) {
}
