package com.metro.demo.repository;

import com.metro.demo.model.PushToken;
import com.metro.demo.model.enums.LineEnum;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

public interface PushTokenRepository extends ReactiveMongoRepository<PushToken, String> {

    Flux<PushToken> findByUserIdIn(Collection<String> userIds);

    Flux<PushToken> findByLinesContaining(LineEnum line);

    Mono<Void> deleteByTokenAndUserId(String token, String userId);
}
