package com.metro.demo.model.mapper;

import com.metro.demo.model.SavedPlace;
import com.metro.demo.model.Station;
import com.metro.demo.model.enums.PlaceTypeEnum;
import com.metro.demo.model.request.SavedPlaceRequest;
import com.metro.demo.model.response.SavedPlaceResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class SavedPlaceMapper {

    public SavedPlace toPlace(String userId, PlaceTypeEnum type, SavedPlaceRequest request) {
        return SavedPlace.builder()
                .userId(userId)
                .type(type)
                .label(request.label())
                .stationId(request.stationId())
                .savedAt(Instant.now())
                .build();
    }

    public SavedPlace updatePlace(SavedPlace place, SavedPlaceRequest request) {
        return place.toBuilder()
                .label(request.label())
                .stationId(request.stationId())
                .savedAt(Instant.now())
                .build();
    }

    public SavedPlaceResponse toResponse(SavedPlace place, Station station) {
        return new SavedPlaceResponse(place.type(), place.label(), place.stationId(), station.name(), station.line());
    }
}
