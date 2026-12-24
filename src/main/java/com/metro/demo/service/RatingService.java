package com.metro.demo.service;

import com.metro.demo.model.enums.LineEnum;
import com.metro.demo.model.mapper.RatingMapper;
import com.metro.demo.model.request.RatingRequest;
import com.metro.demo.model.response.RatingResponse;
import com.metro.demo.model.response.RatingSummaryResponse;
import com.metro.demo.repository.RatingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingRepository repository;
    private final RatingMapper mapper;

    public Mono<RatingSummaryResponse> getSummary(LineEnum line) {
        return repository.findByLine(line)
                .collectList()
                .filter(ratings -> !ratings.isEmpty())
                .map(ratings -> mapper.toSummary(line, ratings))
                .defaultIfEmpty(new RatingSummaryResponse(line, 0, 0, 0, 0));
    }

    public Mono<RatingResponse> postRating(String userId, RatingRequest request) {
        return repository.findByLineAndUserId(request.line(), userId)
                .map(rating -> mapper.updateRating(rating, request))
                .switchIfEmpty(Mono.defer(() -> Mono.just(mapper.toRating(userId, request))))
                .flatMap(repository::save)
                .map(mapper::toResponse);
    }
}
