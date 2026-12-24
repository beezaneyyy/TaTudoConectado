package com.metro.demo.controller;

import com.metro.demo.event.AlertEvents;
import com.metro.demo.model.request.AlertRequest;
import com.metro.demo.model.response.AlertResponse;
import com.metro.demo.model.request.VoteRequest;
import com.metro.demo.model.enums.LineEnum;
import com.metro.demo.service.AlertService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class AlertController {

    private final AlertService service;
    private final AlertEvents events;


    @GetMapping("/lines/{line}/alerts")
    public Flux<AlertResponse> getActiveAlerts(@PathVariable LineEnum line) {
        return service.getActiveAlerts(line);
    }

    @PostMapping("/alerts")
    public Mono<AlertResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AlertRequest request) {
        return service.postAlert(jwt.getSubject(), request);
    }

    @PostMapping("/alerts/{id}/votes")
    public Mono<AlertResponse> vote(@AuthenticationPrincipal Jwt jwt, @PathVariable String id, @Valid @RequestBody VoteRequest request) {
        return service.vote(id, jwt.getSubject(), request);
    }

    @GetMapping(value = "/lines/{line}/alerts/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<AlertResponse> stream(@PathVariable LineEnum line) {
        return events.stream()
                .filter(alert -> alert.line() == line);
    }
}
