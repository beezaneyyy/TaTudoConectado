package com.metro.demo.service;

import com.metro.demo.config.MetroGraph;
import com.metro.demo.event.TripEvents;
import com.metro.demo.exception.NotFoundTripException;
import com.metro.demo.model.Station;
import com.metro.demo.model.Trip;
import com.metro.demo.model.enums.TripStatusEnum;
import com.metro.demo.model.request.PositionRequest;
import com.metro.demo.model.request.TripRequest;
import com.metro.demo.model.response.TripResponse;
import com.metro.demo.repository.StationRepository;
import com.metro.demo.repository.TripRepository;
import com.metro.demo.util.RouteUtil;
import com.metro.demo.util.TripUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TripService {

    private static final Duration REFRESH = Duration.ofSeconds(30);

    private final TripRepository repository;
    private final StationRepository stationRepository;
    private final MetroGraph metroGraph;
    private final RouteUtil routeUtil;
    private final TripUtil util;
    private final TripEvents events;

    public Mono<TripResponse> create(String userId, TripRequest request) {
        return Mono.zip(stationRepository.findAll().collectList(), routeUtil.penalties())
                .filter(tuple -> tuple.getT1().stream().map(Station::id)
                        .filter(id -> id.equals(request.fromStationId()) || id.equals(request.toStationId()))
                        .count() == 2)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "estação não encontrada")))
                .map(tuple -> util.create(userId, request, metroGraph.build(tuple.getT1()), tuple.getT2(), Instant.now()))
                .flatMap(repository::save)
                .map(trip -> util.toResponse(trip, Instant.now()))
                .doOnNext(events::publish);
    }

    public Mono<TripResponse> get(String userId, String id) {
        return findOwned(userId, id)
                .map(trip -> util.toResponse(trip, Instant.now()));
    }

    public Mono<TripResponse> position(String userId, String id, PositionRequest request) {
        return Mono.zip(findOwned(userId, id), stationRepository.findAll().collectList(), routeUtil.penalties())
                .map(tuple -> util.applyPosition(tuple.getT1(), request, tuple.getT2(),
                        metroGraph.build(tuple.getT2()), tuple.getT3(), Instant.now()))
                .flatMap(repository::save)
                .map(trip -> util.toResponse(trip, Instant.now()))
                .doOnNext(events::publish);
    }

    public Mono<Void> end(String userId, String id) {
        return findOwned(userId, id)
                .map(util::end)
                .flatMap(repository::save)
                .map(trip -> util.toResponse(trip, Instant.now()))
                .doOnNext(events::publish)
                .then();
    }

    public Flux<TripResponse> stream(String userId, String id) {
        return findOwned(userId, id)
                .flatMapMany(trip -> Flux.merge(
                        Flux.interval(Duration.ZERO, REFRESH).concatMap(tick -> refresh(id)),
                        events.stream(id)))
                .takeUntil(response -> response.status() != TripStatusEnum.ON_ROUTE);
    }

    private Mono<TripResponse> refresh(String id) {
        return Mono.zip(repository.findById(id), stationRepository.findAll().collectList(), routeUtil.penalties())
                .map(tuple -> util.refresh(tuple.getT1(), metroGraph.build(tuple.getT2()), tuple.getT3(), Instant.now()))
                .flatMap(repository::save)
                .map(trip -> util.toResponse(trip, Instant.now()));
    }

    private Mono<Trip> findOwned(String userId, String id) {
        return repository.findByIdAndUserId(id, userId)
                .switchIfEmpty(Mono.error(new NotFoundTripException()));
    }
}
