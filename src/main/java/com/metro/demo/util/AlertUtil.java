package com.metro.demo.util;

import com.metro.demo.model.Alert;
import com.metro.demo.model.Station;
import com.metro.demo.model.mapper.AlertMapper;
import com.metro.demo.model.request.VoteRequest;
import com.metro.demo.model.response.AlertResponse;
import com.metro.demo.service.StationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class AlertUtil {

    private final StationService stationService;
    private final AlertMapper alertMapper;

    public Alert confirm(Alert alert, String userId) {
        Set<String> confirmed = add(alert.confirmedBy(), userId);
        Set<String> denied = remove(alert.deniedBy(), userId);
        return alert.toBuilder()
                .confirmedBy(confirmed)
                .deniedBy(denied)
                .lastConfirmedAt(Instant.now())
                .active(denied.size() <= confirmed.size())
                .build();
    }

    public Alert deny(Alert alert, String userId) {
        Set<String> confirmed = remove(alert.confirmedBy(), userId);
        Set<String> denied = add(alert.deniedBy(), userId);
        return alert.toBuilder()
                .confirmedBy(confirmed)
                .deniedBy(denied)
                .active(denied.size() <= confirmed.size())
                .build();
    }

    public Set<String> add(Set<String> set, String userId) {
        return Stream.concat(Stream.ofNullable(set).flatMap(Set::stream), Stream.of(userId))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public Set<String> remove(Set<String> set, String userId) {
        return Stream.ofNullable(set).flatMap(Set::stream)
                .filter(id -> !id.equals(userId))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public Alert applyVote(Alert alert, String userId, VoteRequest request) {
        if (request.stillThere()) {
            return confirm(alert, userId);
        }
        return deny(alert, userId);
    }

    public Mono<AlertResponse> withNames(Alert alert) {
        return stationService.getStationsByLine(alert.line())
                .collectMap(Station::id, Station::name)
                .map(names -> alertMapper.toResponse(alert, names));
    }
}
