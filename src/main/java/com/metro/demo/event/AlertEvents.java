package com.metro.demo.event;

import com.metro.demo.model.response.AlertResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class AlertEvents {

    private final Sinks.Many<AlertResponse> sink = Sinks.many().multicast().directBestEffort();

    public void publish(AlertResponse alert) {
        sink.tryEmitNext(alert);
    }

    public Flux<AlertResponse> stream() {
        return sink.asFlux();
    }
}
