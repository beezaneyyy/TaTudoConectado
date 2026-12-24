package com.metro.demo.controller;

import com.metro.demo.model.enums.LineEnum;
import com.metro.demo.model.request.RatingRequest;
import com.metro.demo.model.response.RatingResponse;
import com.metro.demo.model.response.RatingSummaryResponse;
import com.metro.demo.service.RatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class RatingController {

    private final RatingService service;

    @GetMapping("/lines/{line}/ratings")
    public Mono<RatingSummaryResponse> getSummary(@PathVariable LineEnum line) {
        return service.getSummary(line);
    }

    @PostMapping("/ratings")
    public Mono<RatingResponse> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RatingRequest request) {
        return service.postRating(jwt.getSubject(), request);
    }
}
