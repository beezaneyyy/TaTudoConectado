package com.metro.demo.model;

import com.metro.demo.model.enums.PositionSourceEnum;
import com.metro.demo.model.enums.TripStatusEnum;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document("trips")
@Builder(toBuilder = true)
public record Trip(
        @Id String id,
        String userId,
        String fromStationId,
        String toStationId,
        List<String> path,
        List<Integer> legMinutes,
        int baseMinutes,
        int anchorIndex,
        String anchorStationId,
        Instant anchorAt,
        Instant startedAt,
        TripStatusEnum status,
        PositionSourceEnum source) {
}
