package com.metro.demo.model.response;

import com.metro.demo.model.enums.AlertTypeEnum;
import com.metro.demo.model.enums.LineEnum;

import org.springframework.data.mongodb.core.mapping.Document;


@Document
public record StatusResponse(
        LineEnum line,
        AlertTypeEnum alertType,
        String stationId,
        String toStationId)
{}
