package com.metro.demo.controller;

import com.metro.demo.model.response.TourResponse;
import com.metro.demo.service.TourService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequiredArgsConstructor
public class TourController {

    private final TourService service;

    @GetMapping("/tours")
    public Flux<TourResponse> getTours() {
        return service.getTours();
    }
}
