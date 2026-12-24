package com.metro.demo.repository;

import com.metro.demo.model.Rating;
import com.metro.demo.model.enums.LineEnum;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface RatingRepository extends ReactiveMongoRepository<Rating, String> {
    Mono<Rating> findByLineAndUserId(LineEnum line, String userId);

    Flux<Rating> findByLine(LineEnum line);
}
