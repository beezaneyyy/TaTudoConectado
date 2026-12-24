package com.metro.demo.service;

import com.metro.demo.config.MetroGraph;
import com.metro.demo.model.Edge;
import com.metro.demo.model.Route;
import com.metro.demo.model.Station;
import com.metro.demo.model.response.TripOptionResponse;
import com.metro.demo.repository.StationRepository;
import com.metro.demo.util.RouteUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RouteService {

    private static final int STATIONS_NEAR_EACH_END = 5;
    private static final int OPTIONS = 3;

    private final MetroGraph metroGraph;
    private final StationRepository stationRepository;
    private final RouteUtil util;
    private final WalkingService walkingService;

    public Mono<Route> getRoute(String from, String to) {
        return Mono.zip(stationRepository.findAll().collectList(), util.penalties())
                .map(tuple -> {
                    Map<String, String> names = tuple.getT1().stream()
                            .collect(Collectors.toMap(Station::id, Station::name));
                    Map<String, List<Edge>> graph = metroGraph.build(tuple.getT1());
                    Route base = metroGraph.shortestPath(graph, from, to, Map.of());
                    Route withAlerts = metroGraph.shortestPath(graph, from, to, tuple.getT2());
                    List<String> path = withAlerts.path().stream()
                            .map(names::get)
                            .toList();
                    return new Route(withAlerts.minutes(), withAlerts.minutes() - base.minutes(), path);
                });
    }

    public Flux<TripOptionResponse> trip(double fromLat, double fromLng, double toLat, double toLng) {
        return Mono.zip(stationRepository.findAll().collectList(), util.penalties())
                .flatMapMany(tuple -> {
                    List<Station> stations = tuple.getT1();
                    Map<String, Integer> penalties = tuple.getT2();
                    Map<String, List<Edge>> graph = metroGraph.build(stations);
                    List<Station> origins = metroGraph.nearest(stations, fromLat, fromLng, STATIONS_NEAR_EACH_END);
                    List<Station> destinations = metroGraph.nearest(stations, toLat, toLng, STATIONS_NEAR_EACH_END);
                    return Mono.zip(walkingService.fromPoint(fromLat, fromLng, origins),
                                    walkingService.toPoint(destinations, toLat, toLng))
                            .flatMapIterable(walks -> origins.stream()
                                    .flatMap(origin -> destinations.stream()
                                            .map(destination -> util.option(graph, penalties, origin, destination,
                                                    walks.getT1().get(origin.id()),
                                                    walks.getT2().get(destination.id()))))
                                    .sorted(Comparator.comparingInt(TripOptionResponse::totalMinutes))
                                    .collect(Collectors.toMap(TripOptionResponse::fromStationId, option -> option,
                                            (first, second) -> first, LinkedHashMap::new))
                                    .values().stream()
                                    .limit(OPTIONS)
                                    .toList());
                });
    }
}
