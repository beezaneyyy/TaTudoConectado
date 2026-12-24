package com.metro.demo.repository;

import com.metro.demo.model.SavedPlace;
import com.metro.demo.model.enums.PlaceTypeEnum;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

public interface SavedPlaceRepository extends ReactiveMongoRepository<SavedPlace, String> {

    Mono<SavedPlace> findByUserIdAndType(String userId, PlaceTypeEnum type);

    Flux<SavedPlace> findByUserId(String userId);

    Flux<SavedPlace> findByStationIdIn(Collection<String> stationIds);

    Mono<Void> deleteByUserIdAndType(String userId, PlaceTypeEnum type);
}
