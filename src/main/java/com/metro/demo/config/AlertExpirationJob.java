package com.metro.demo.config;

import com.metro.demo.repository.AlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
public class AlertExpirationJob {

    private final AlertRepository repository;

    @Scheduled(fixedRate = 600000)
    public Mono<Void> schedule() {
        Instant limit = Instant.now().minus(30, ChronoUnit.MINUTES);
        return repository.findByActiveTrueAndLastConfirmedAtBefore(limit)
                .map(alert -> alert.toBuilder()
                    .active(false)
                        .build())
                .flatMap(repository::save)
                .then();
    }
}
