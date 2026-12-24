package com.metro.demo.repository;

import com.metro.demo.model.Line;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface LineRepository extends ReactiveMongoRepository<Line, String> {
    Flux<Line> findAllByOrderByNumberAsc();
}
