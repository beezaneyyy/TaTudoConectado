package com.metro.demo.model;

import com.metro.demo.model.enums.LineEnum;
import com.metro.demo.model.enums.StationTagEnum;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document("stations")
public record Station (
    @Id String id,
    String name,
    LineEnum line,
    int position,
    boolean transfer,
    double latitude,
    double longitude,
    List<StationTagEnum> tags
)
{}
