package com.metro.demo.service;

import com.metro.demo.exception.NotFoundLineException;
import com.metro.demo.model.Alert;
import com.metro.demo.model.Line;
import com.metro.demo.model.response.AllowedResponse;
import com.metro.demo.repository.LineRepository;
import com.metro.demo.util.LineUtil;
import org.springframework.stereotype.Service;

import com.metro.demo.model.response.StatusResponse;
import com.metro.demo.model.enums.LineEnum;
import com.metro.demo.repository.AlertRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class LineService {

    private final AlertRepository repository;
    private final LineRepository lineRepository;
    private final LineUtil util;

    
    public Mono<StatusResponse> getLineStatus(LineEnum line) {
        return repository.findByLineAndActiveTrue(line)
                .filter(alert -> alert.confirmedBy().size() >= 10)
                .sort(Comparator.comparing(Alert::type)
                        .thenComparing(alert -> alert.confirmedBy().size())
                        .reversed())
                .next()
                .map(alert -> new StatusResponse(line, alert.type(), alert.stationId(), alert.toStationId()))
                .defaultIfEmpty(new StatusResponse(line, null, null, null));
    }

    public Flux<StatusResponse> getAllStatus() {
        return Flux.fromArray(LineEnum.values())
            .concatMap(this::getLineStatus);
    }

    public Flux<Line> getLines() {
        return lineRepository.findAllByOrderByNumberAsc();
    }

    public Mono<AllowedResponse> getAllowed(LineEnum line) {
       ZonedDateTime now = ZonedDateTime.now(ZoneId.of("America/Sao_Paulo"));
                return lineRepository.findById(line.name())
                        .switchIfEmpty(Mono.error(new NotFoundLineException()))
                        .map(l -> new AllowedResponse(line, util.allowed(l.bikeHours(), now), util.allowed(l.petHours(), now)));
    }
}
