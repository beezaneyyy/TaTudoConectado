package com.metro.demo.repository;

import com.metro.demo.model.CarReport;
import com.metro.demo.model.enums.LineEnum;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Instant;

public interface CarReportRepository extends ReactiveMongoRepository<CarReport, String> {
    Mono<CarReport> findByUserIdAndLineAndStationIdAndCarAndReportedAtAfter(
            String userId, LineEnum line, String stationId, int car, Instant after);

    Flux<CarReport> findByLineAndStationIdAndReportedAtAfter(
            LineEnum line, String stationId, Instant after);
}
