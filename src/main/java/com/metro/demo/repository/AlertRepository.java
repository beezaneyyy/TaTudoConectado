package com.metro.demo.repository;

import com.metro.demo.model.Alert;
import com.metro.demo.model.enums.AlertTypeEnum;
import com.metro.demo.model.enums.LineEnum;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

public interface AlertRepository extends ReactiveMongoRepository<Alert, String>, AlertRepositoryCustom {

    Mono<Alert> findByLineAndTypeAndStationIdAndToStationIdAndActiveTrue(
            LineEnum line, AlertTypeEnum type, String stationId, String toStationId);

    Flux<Alert> findByLineAndActiveTrue(LineEnum line);

    Flux<Alert> findByActiveTrueAndLastConfirmedAtBefore(Instant limit);

    Flux<Alert> findByActiveTrue();
}
