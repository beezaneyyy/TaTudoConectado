package com.metro.demo.util;

import com.metro.demo.config.MetroGraph;
import com.metro.demo.model.Alert;
import com.metro.demo.model.Edge;
import com.metro.demo.model.Route;
import com.metro.demo.model.Station;
import com.metro.demo.model.response.TripOptionResponse;
import com.metro.demo.repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class RouteUtil {

    private final AlertRepository alertRepository;
    private final MetroGraph metroGraph;

    public TripOptionResponse option(Map<String, List<Edge>> graph, Map<String, Integer> penalties,
                                     Station origin, Station destination, int walkTo, int walkFrom) {
        Route base = metroGraph.shortestPath(graph, origin.id(), destination.id(), Map.of());
        Route withAlerts = metroGraph.shortestPath(graph, origin.id(), destination.id(), penalties);
        Route route = new Route(withAlerts.minutes(), withAlerts.minutes() - base.minutes(), withAlerts.path());
        return new TripOptionResponse(origin.id(), walkTo, route, walkFrom, walkTo + route.minutes() + walkFrom);
    }

    public Mono<Map<String, Integer>> penalties() {
        return alertRepository.findByActiveTrue()
                .filter(alert -> alert.confirmedBy().size() >= 10)
                .collect(Collectors.toMap(Alert::stationId, alert -> alert.type().penalty(), Integer::sum));
    }
}
