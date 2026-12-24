package com.metro.demo.service;

import com.metro.demo.model.Station;
import com.metro.demo.repository.StationRepository;
import org.springframework.stereotype.Service;

import com.metro.demo.model.enums.LineEnum;


import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;


@Service
@RequiredArgsConstructor
public class StationService {

    private final StationRepository repository;

    public Flux<Station> getStationsByLine(LineEnum line) {
        return repository.findByLineOrderByPositionAsc(line);
    }
}
