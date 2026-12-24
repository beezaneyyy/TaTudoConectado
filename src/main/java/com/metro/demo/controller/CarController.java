package com.metro.demo.controller;

import com.metro.demo.model.enums.LineEnum;
import com.metro.demo.model.request.CarReportRequest;
import com.metro.demo.model.response.CarsResponse;
import com.metro.demo.service.CarReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class CarController {

    private final CarReportService service;

    @GetMapping("/lines/{line}/stations/{stationId}/cars")
    public Mono<CarsResponse> getCars(@PathVariable LineEnum line, @PathVariable String stationId) {
        return service.getCars(line, stationId);
    }

    @PostMapping("/car-reports")
    public Mono<CarsResponse> report(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CarReportRequest request) {
        return service.carReport(jwt.getSubject(), request);
    }
}
