package com.metro.demo.service;

import com.metro.demo.event.AlertEvents;
import com.metro.demo.exception.NotFoundAlertException;
import com.metro.demo.model.*;
import com.metro.demo.model.enums.LineEnum;
import com.metro.demo.model.mapper.AlertMapper;
import com.metro.demo.model.request.AlertRequest;
import com.metro.demo.model.request.VoteRequest;
import com.metro.demo.model.response.AlertResponse;
import com.metro.demo.repository.AlertRepository;
import com.metro.demo.util.AlertUtil;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertRepository repository;
    private final AlertMapper mapper;
    private final StationService stationService;
    private final AlertEvents events;
    private final AlertUtil util;

    public Flux<AlertResponse> getActiveAlerts(LineEnum line) {
        return stationService.getStationsByLine(line)
                .collectMap(Station::id, Station::name)
                .flatMapMany(names -> repository.findByLineAndActiveTrue(line)
                        .map(alert -> mapper.toResponse(alert, names)));
    }

    public Mono<AlertResponse> postAlert(String userId, AlertRequest request) {
        return repository.confirmOrCreate(userId, request)
                .flatMap(util::withNames)
                .doOnNext(events::publish);
    }

    public Mono<AlertResponse> vote(String id, String userId, VoteRequest request) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new NotFoundAlertException()))
                .map(alert -> util.applyVote(alert, userId, request))
                .flatMap(repository::save)
                .flatMap(util::withNames)
                .doOnNext(events::publish);
    }
}
