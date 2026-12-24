package com.metro.demo.service;

import com.metro.demo.model.Station;
import com.metro.demo.model.Tour;
import com.metro.demo.model.response.TourResponse;
import com.metro.demo.repository.StationRepository;
import com.metro.demo.repository.TourRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class TourService {

    private final TourRepository repository;
    private final StationRepository stationRepository;

    public Flux<TourResponse> getTours() {
        return stationRepository.findAll()
                .collectMap(Station::id, Function.identity())
                .flatMapMany(stations -> repository.findAll()
                        .filter(tour -> stations.containsKey(tour.stationId()))
                        .map(tour -> toResponse(tour, stations)));
    }

    private TourResponse toResponse(Tour tour, Map<String, Station> stations) {
        Station station = stations.get(tour.stationId());
        return new TourResponse(tour.id(), tour.name(), station.id(), station.name(), station.line(), tour.walkMinutes());
    }
}
