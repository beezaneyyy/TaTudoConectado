package com.metro.demo.controller;

import com.metro.demo.model.request.PositionRequest;
import com.metro.demo.model.request.TripRequest;
import com.metro.demo.model.response.TripResponse;
import com.metro.demo.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class TripController {

    private final TripService service;

    @PostMapping("/trips")
    public Mono<TripResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TripRequest request) {
        return service.create(jwt.getSubject(), request);
    }

    @GetMapping("/trips/{id}")
    public Mono<TripResponse> get(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return service.get(jwt.getSubject(), id);
    }

    @PostMapping("/trips/{id}/position")
    public Mono<TripResponse> position(@AuthenticationPrincipal Jwt jwt, @PathVariable String id,
                                       @RequestBody PositionRequest request) {
        return service.position(jwt.getSubject(), id, request);
    }

    @DeleteMapping("/trips/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> end(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return service.end(jwt.getSubject(), id);
    }

    @GetMapping(value = "/trips/{id}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<TripResponse> stream(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return service.stream(jwt.getSubject(), id);
    }
}
