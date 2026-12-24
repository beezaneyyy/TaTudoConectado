package com.metro.demo.service;

import com.metro.demo.model.enums.LineEnum;
import com.metro.demo.model.mapper.CarReportMapper;
import com.metro.demo.model.request.CarReportRequest;
import com.metro.demo.model.response.CarsResponse;
import com.metro.demo.repository.CarReportRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class CarReportService {

    private final CarReportRepository repository;
    private final CarReportMapper mapper;

    public Mono<CarsResponse> getCars(LineEnum line, String stationId) {
        Instant after = Instant.now().minus(15, ChronoUnit.MINUTES);

        return repository.findByLineAndStationIdAndReportedAtAfter(line, stationId, after)
                .collectList()
                .map(reports -> mapper.toResponse(line, stationId, reports));
    }

    public Mono<CarsResponse> carReport(String userId, CarReportRequest request) {
        Instant after = Instant.now().minus(15, ChronoUnit.MINUTES);

        return repository.findByUserIdAndLineAndStationIdAndCarAndReportedAtAfter(
                        userId, request.line(), request.stationId(), request.car(), after)
                .map(report -> mapper.updateReport(report, request))
                .switchIfEmpty(Mono.fromSupplier(() -> mapper.toReport(userId, request)))
                .flatMap(repository::save)
                .flatMap(saved -> getCars(saved.line(), saved.stationId()));
    }
}