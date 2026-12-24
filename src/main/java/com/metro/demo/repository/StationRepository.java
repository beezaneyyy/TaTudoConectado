package com.metro.demo.repository;

import com.metro.demo.model.Station;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.metro.demo.model.enums.LineEnum;

import reactor.core.publisher.Flux;

public interface StationRepository extends ReactiveMongoRepository<Station, String> {

    Flux<Station> findByLineOrderByPositionAsc(LineEnum line);

}
