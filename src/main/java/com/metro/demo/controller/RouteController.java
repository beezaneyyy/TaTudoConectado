package com.metro.demo.controller;

import com.metro.demo.model.Route;
import com.metro.demo.model.response.TripOptionResponse;
import com.metro.demo.service.RouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class RouteController {

    private final RouteService service;


    @GetMapping("/routes")
    public Mono<Route> getRoute(@RequestParam String from, @RequestParam String to) {
        return service.getRoute(from, to);
    }

    @GetMapping("/routes/trip")
    public Flux<TripOptionResponse> trip(@RequestParam double fromLat, @RequestParam double fromLng,
                                         @RequestParam double toLat, @RequestParam double toLng) {
        return service.trip(fromLat, fromLng, toLat, toLng);
    }
}
