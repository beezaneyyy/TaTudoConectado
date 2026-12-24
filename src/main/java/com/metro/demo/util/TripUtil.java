package com.metro.demo.util;

import com.metro.demo.config.MetroGraph;
import com.metro.demo.model.Edge;
import com.metro.demo.model.Route;
import com.metro.demo.model.Station;
import com.metro.demo.model.Trip;
import com.metro.demo.model.enums.PositionSourceEnum;
import com.metro.demo.model.enums.TripStatusEnum;
import com.metro.demo.model.request.PositionRequest;
import com.metro.demo.model.request.TripRequest;
import com.metro.demo.model.response.TripResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class TripUtil {

    private static final double MAX_ACCURACY_METERS = 150;
    private static final double MAX_DISTANCE_KM = 0.3;
    private static final int ARRIVAL_GRACE_MINUTES = 5;

    private final MetroGraph metroGraph;

    public Trip create(String userId, TripRequest request, Map<String, List<Edge>> graph,
                       Map<String, Integer> penalties, Instant now) {
        Route base = metroGraph.shortestPath(graph, request.fromStationId(), request.toStationId(), Map.of());
        Route withAlerts = metroGraph.shortestPath(graph, request.fromStationId(), request.toStationId(), penalties);
        return Trip.builder()
                .userId(userId)
                .fromStationId(request.fromStationId())
                .toStationId(request.toStationId())
                .path(withAlerts.path())
                .legMinutes(legs(graph, penalties, withAlerts.path()))
                .baseMinutes(base.minutes())
                .anchorIndex(0)
                .anchorStationId(request.fromStationId())
                .anchorAt(now)
                .startedAt(now)
                .status(TripStatusEnum.ON_ROUTE)
                .source(PositionSourceEnum.ESTIMATED)
                .build();
    }

    public Trip applyPosition(Trip trip, PositionRequest request, List<Station> stations,
                              Map<String, List<Edge>> graph, Map<String, Integer> penalties, Instant now) {
        Station station = resolve(request, stations);
        if (station == null || trip.status() != TripStatusEnum.ON_ROUTE) {
            return trip;
        }
        Map<String, String> names = stations.stream().collect(Collectors.toMap(Station::id, Station::name));
        boolean onRoute = trip.path().stream().anyMatch(id -> station.name().equals(names.get(id)));
        if (!onRoute) {
            return reroute(trip, station.id(), graph, penalties, source(request), now);
        }
        int index = forwardIndex(trip, station.name(), names);
        if (index <= trip.anchorIndex()) {
            return trip;
        }
        return trip.toBuilder()
                .anchorIndex(index)
                .anchorStationId(trip.path().get(index))
                .anchorAt(now)
                .source(source(request))
                .status(status(index, trip.path().size()))
                .build();
    }

    public Trip refresh(Trip trip, Map<String, List<Edge>> graph, Map<String, Integer> penalties, Instant now) {
        if (trip.status() != TripStatusEnum.ON_ROUTE) {
            return trip;
        }
        long elapsed = Duration.between(trip.anchorAt(), now).toMinutes();
        if (elapsed >= remainingFromAnchor(trip) + ARRIVAL_GRACE_MINUTES) {
            return arrive(trip, now);
        }
        Route route = metroGraph.shortestPath(graph, trip.anchorStationId(), trip.toStationId(), penalties);
        List<Integer> newLegs = legs(graph, penalties, route.path());
        return trip.toBuilder()
                .path(Stream.concat(trip.path().subList(0, trip.anchorIndex()).stream(), route.path().stream())
                        .toList())
                .legMinutes(Stream.concat(trip.legMinutes().subList(0, trip.anchorIndex() + 1).stream(),
                                newLegs.subList(1, newLegs.size()).stream())
                        .toList())
                .build();
    }

    public Trip end(Trip trip) {
        return trip.toBuilder()
                .status(TripStatusEnum.ENDED)
                .build();
    }

    public TripResponse toResponse(Trip trip, Instant now) {
        int remainingFromAnchor = remainingFromAnchor(trip);
        long elapsed = Duration.between(trip.anchorAt(), now).toMinutes();
        int remaining = (int) Math.max(0, remainingFromAnchor - elapsed);
        Instant eta = now.plus(Duration.ofMinutes(remaining));
        Instant planned = trip.startedAt().plus(Duration.ofMinutes(trip.baseMinutes()));
        int delay = (int) Math.max(0, Duration.between(planned, eta).toMinutes());
        return new TripResponse(
                trip.id(),
                trip.status(),
                trip.path(),
                trip.legMinutes(),
                trip.anchorStationId(),
                trip.anchorAt(),
                trip.path().get(estimatedIndex(trip, elapsed)),
                remaining,
                eta,
                delay,
                trip.source());
    }

    private int remainingFromAnchor(Trip trip) {
        List<Integer> legs = trip.legMinutes();
        return legs.subList(trip.anchorIndex() + 1, legs.size()).stream()
                .mapToInt(Integer::intValue)
                .sum();
    }

    private Trip arrive(Trip trip, Instant now) {
        int last = trip.path().size() - 1;
        return trip.toBuilder()
                .anchorIndex(last)
                .anchorStationId(trip.path().get(last))
                .anchorAt(now)
                .source(PositionSourceEnum.ESTIMATED)
                .status(TripStatusEnum.ARRIVED)
                .build();
    }

    private Station resolve(PositionRequest request, List<Station> stations) {
        Map<String, Station> byId = stations.stream().collect(Collectors.toMap(Station::id, Function.identity()));
        if (request.stationId() != null) {
            return byId.get(request.stationId());
        }
        if (request.latitude() == null || request.longitude() == null) {
            return null;
        }
        if (request.accuracy() != null && request.accuracy() > MAX_ACCURACY_METERS) {
            return null;
        }
        Station nearest = metroGraph.nearest(stations, request.latitude(), request.longitude(), 1).get(0);
        double km = metroGraph.distanceKm(request.latitude(), request.longitude(), nearest.latitude(), nearest.longitude());
        if (km > MAX_DISTANCE_KM) {
            return null;
        }
        return nearest;
    }

    private Trip reroute(Trip trip, String fromStationId, Map<String, List<Edge>> graph,
                         Map<String, Integer> penalties, PositionSourceEnum source, Instant now) {
        Route route = metroGraph.shortestPath(graph, fromStationId, trip.toStationId(), penalties);
        return trip.toBuilder()
                .path(route.path())
                .legMinutes(legs(graph, penalties, route.path()))
                .anchorIndex(0)
                .anchorStationId(fromStationId)
                .anchorAt(now)
                .source(source)
                .status(status(0, route.path().size()))
                .build();
    }

    private List<Integer> legs(Map<String, List<Edge>> graph, Map<String, Integer> penalties, List<String> path) {
        return IntStream.range(0, path.size())
                .mapToObj(i -> legMinutes(graph, penalties, path, i))
                .toList();
    }

    private int legMinutes(Map<String, List<Edge>> graph, Map<String, Integer> penalties, List<String> path, int i) {
        if (i == 0) {
            return 0;
        }
        int edge = graph.getOrDefault(path.get(i - 1), List.of()).stream()
                .filter(e -> e.to().equals(path.get(i)))
                .mapToInt(Edge::minutes)
                .limit(1)
                .sum();
        return edge + penalties.getOrDefault(path.get(i), 0);
    }

    private int forwardIndex(Trip trip, String name, Map<String, String> names) {
        for (int i = trip.anchorIndex(); i < trip.path().size(); i++) {
            if (name.equals(names.get(trip.path().get(i)))) {
                return i;
            }
        }
        return -1;
    }

    private int estimatedIndex(Trip trip, long elapsed) {
        int estimated = trip.anchorIndex();
        int total = 0;
        for (int i = trip.anchorIndex() + 1; i < trip.path().size(); i++) {
            total += trip.legMinutes().get(i);
            if (total <= elapsed) {
                estimated = i;
            }
        }
        return estimated;
    }

    private TripStatusEnum status(int index, int size) {
        if (index >= size - 1) {
            return TripStatusEnum.ARRIVED;
        }
        return TripStatusEnum.ON_ROUTE;
    }

    private PositionSourceEnum source(PositionRequest request) {
        if (request.stationId() != null) {
            return PositionSourceEnum.MANUAL;
        }
        return PositionSourceEnum.GPS;
    }
}
