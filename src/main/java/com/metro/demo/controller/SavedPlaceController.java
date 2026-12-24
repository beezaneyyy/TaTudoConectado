package com.metro.demo.controller;

import com.metro.demo.model.enums.PlaceTypeEnum;
import com.metro.demo.model.request.SavedPlaceRequest;
import com.metro.demo.model.response.SavedPlaceResponse;
import com.metro.demo.repository.SavedPlaceRepository;
import com.metro.demo.service.SavedPlaceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class SavedPlaceController {

    private final SavedPlaceService service;

    @GetMapping("/me/places")
    public Flux<SavedPlaceResponse> getSavedPlaces(@AuthenticationPrincipal Jwt jwt) {
        return service.getSavedPlaces(jwt.getSubject());
    }

    @PutMapping("/me/places/{type}")
    public Mono<SavedPlaceResponse> savePlace(@AuthenticationPrincipal Jwt jwt, @PathVariable PlaceTypeEnum type,
                                              @Valid @RequestBody SavedPlaceRequest request) {
        return service.savePlace(jwt.getSubject(), type, request);
    }

    @DeleteMapping("/me/places/{type}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deletePlace(@AuthenticationPrincipal Jwt jwt, @PathVariable PlaceTypeEnum type) {
        return service.deletePlace(jwt.getSubject(), type);
    }
}
