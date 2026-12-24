package com.metro.demo.model.mapper;

import com.metro.demo.model.Rating;
import com.metro.demo.model.enums.LineEnum;
import com.metro.demo.model.request.RatingRequest;
import com.metro.demo.model.response.RatingResponse;
import com.metro.demo.model.response.RatingSummaryResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class RatingMapper {

    public RatingResponse toResponse(Rating rating) {
        return new RatingResponse(
                rating.line(),
                rating.accessibility(),
                rating.conservation(),
                rating.seats(),
                rating.ratedAt());
    }

    public RatingSummaryResponse toSummary(LineEnum line, List<Rating> ratings) {
        return new RatingSummaryResponse(
                line,
                ratings.stream().mapToInt(Rating::accessibility).sum() / (double) ratings.size(),
                ratings.stream().mapToInt(Rating::conservation).sum() / (double) ratings.size(),
                ratings.stream().mapToInt(Rating::seats).sum() / (double) ratings.size(),
                ratings.size());
    }

    public Rating toRating(String userId, RatingRequest request) {
        return Rating.builder()
                .line(request.line())
                .userId(userId)
                .accessibility(request.accessibility())
                .conservation(request.conservation())
                .seats(request.seats())
                .ratedAt(Instant.now())
                .build();
    }


    public Rating updateRating(Rating rating, RatingRequest request) {
        return rating.toBuilder()
                .accessibility(request.accessibility())
                .conservation(request.conservation())
                .seats(request.seats())
                .ratedAt(Instant.now())
                .build();
    }
}
