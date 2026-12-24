package com.metro.demo.service;

import com.metro.demo.model.SavedPlace;
import com.metro.demo.model.enums.PlaceTypeEnum;
import com.metro.demo.model.mapper.SavedPlaceMapper;
import com.metro.demo.model.request.SavedPlaceRequest;
import com.metro.demo.model.response.SavedPlaceResponse;
import com.metro.demo.repository.SavedPlaceRepository;
import com.metro.demo.repository.StationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class SavedPlaceService {

    private final SavedPlaceRepository repository;
    private final StationRepository stationRepository;
    private final SavedPlaceMapper mapper;

    public Flux<SavedPlaceResponse> getSavedPlaces(String userId) {
        return repository.findByUserId(userId)
                .flatMap(this::withStation);
    }

    public Mono<SavedPlaceResponse> savePlace(String userId, PlaceTypeEnum type, SavedPlaceRequest request) {
        return repository.findByUserIdAndType(userId, type)
                .map(place -> mapper.updatePlace(place, request))
                .switchIfEmpty(Mono.fromSupplier(() -> mapper.toPlace(userId, type, request)))
                .flatMap(repository::save)
                .flatMap(this::withStation);
    }

    public Mono<Void> deletePlace(String userId, PlaceTypeEnum type) {
        return repository.deleteByUserIdAndType(userId, type);
    }

    private Mono<SavedPlaceResponse> withStation(SavedPlace place) {
        return stationRepository.findById(place.stationId())
                .map(station -> mapper.toResponse(place, station));
    }
}
