package com.metro.demo.controller;

import com.metro.demo.model.Station;
import com.metro.demo.service.StationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.metro.demo.model.enums.LineEnum;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@RestController
@RequiredArgsConstructor
public class StationController {

    private final StationService service;

    @GetMapping("/lines/{line}/stations")
    public Flux<Station> getStations(@PathVariable LineEnum line) {
        return service.getStationsByLine(line);
    }
}