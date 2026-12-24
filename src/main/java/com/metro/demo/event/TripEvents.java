package com.metro.demo.event;

import com.metro.demo.model.response.TripResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

@Component
public class TripEvents {

    private final Sinks.Many<TripResponse> sink = Sinks.many().multicast().directBestEffort();

    public void publish(TripResponse trip) {
        sink.tryEmitNext(trip);
    }

    public Flux<TripResponse> stream(String tripId) {
        return sink.asFlux()
                .filter(trip -> trip.id().equals(tripId));
    }
}
