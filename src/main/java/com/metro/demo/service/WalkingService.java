package com.metro.demo.service;

import com.metro.demo.config.MetroGraph;
import com.metro.demo.model.OsrmTable;
import com.metro.demo.model.Station;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class WalkingService {

    private static final double DETOUR = 1.3;
    private static final double MINUTES_PER_KM = 12;

    private final WebClient walkingClient;
    private final MetroGraph metroGraph;

    public Mono<Map<String, Integer>> fromPoint(double lat, double lng, List<Station> stations) {
        String coords = point(lat, lng) + ";" + join(stations);
        String destinations = indexes(1, stations.size());
        return table(coords, "0", destinations)
                .map(table -> byStation(stations, i -> table.durations().get(0).get(i)))
                .onErrorResume(error -> Mono.just(fallback(lat, lng, stations)));
    }

    public Mono<Map<String, Integer>> toPoint(List<Station> stations, double lat, double lng) {
        String coords = join(stations) + ";" + point(lat, lng);
        String sources = indexes(0, stations.size());
        return table(coords, sources, String.valueOf(stations.size()))
                .map(table -> byStation(stations, i -> table.durations().get(i).get(0)))
                .onErrorResume(error -> Mono.just(fallback(lat, lng, stations)));
    }

    private Mono<OsrmTable> table(String coords, String sources, String destinations) {
        return walkingClient.get()
                .uri("/routed-foot/table/v1/foot/{coords}?sources={sources}&destinations={destinations}&annotations=duration",
                        coords, sources, destinations)
                .retrieve()
                .bodyToMono(OsrmTable.class)
                .timeout(Duration.ofSeconds(3))
                .filter(table -> "Ok".equals(table.code()));
    }

    private Map<String, Integer> byStation(List<Station> stations, Function<Integer, Double> seconds) {
        return IntStream.range(0, stations.size())
                .boxed()
                .collect(Collectors.toMap(
                        i -> stations.get(i).id(),
                        i -> minutes(seconds.apply(i))));
    }

    private int minutes(Double seconds) {
        return (int) Math.round(seconds / 60);
    }

    private Map<String, Integer> fallback(double lat, double lng, List<Station> stations) {
        return stations.stream()
                .collect(Collectors.toMap(Station::id,
                        s -> (int) Math.round(metroGraph.distanceKm(lat, lng, s.latitude(), s.longitude()) * DETOUR * MINUTES_PER_KM)));
    }

    private String point(double lat, double lng) {
        return lng + "," + lat;
    }

    private String join(List<Station> stations) {
        return stations.stream()
                .map(s -> point(s.latitude(), s.longitude()))
                .collect(Collectors.joining(";"));
    }

    private String indexes(int start, int count) {
        return IntStream.range(start, start + count)
                .mapToObj(String::valueOf)
                .collect(Collectors.joining(";"));
    }
}
