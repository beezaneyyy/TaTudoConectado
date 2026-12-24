package com.metro.demo.repository;

import com.metro.demo.model.Trip;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import com.metro.demo.model.enums.TripStatusEnum;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

public interface TripRepository extends ReactiveMongoRepository<Trip, String> {

    Mono<Trip> findByIdAndUserId(String id, String userId);

    Flux<Trip> findByStatusAndPathIn(TripStatusEnum status, Collection<String> stationIds);
}
