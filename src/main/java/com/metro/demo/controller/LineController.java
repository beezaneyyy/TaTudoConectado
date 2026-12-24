package com.metro.demo.controller;

import com.metro.demo.model.Line;
import com.metro.demo.model.response.AllowedResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.metro.demo.model.response.StatusResponse;
import com.metro.demo.model.enums.LineEnum;
import com.metro.demo.service.LineService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class LineController {

    private final LineService service;

    @GetMapping("/status")
    public Flux<StatusResponse> getAllStatus() {
        return service.getAllStatus();
    }

    @GetMapping("/lines")
    public Flux<Line> getLines() {
        return service.getLines();
    }

    @GetMapping("/lines/{line}/allowed")

    public Mono<AllowedResponse> getAllowed(@PathVariable LineEnum line) {
        return service.getAllowed(line);
    }
}