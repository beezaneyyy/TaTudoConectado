package com.metro.demo.repository;

import com.metro.demo.model.Alert;
import com.metro.demo.model.request.AlertRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import reactor.core.publisher.Mono;

import java.time.Instant;

@RequiredArgsConstructor
public class AlertRepositoryCustomImpl implements AlertRepositoryCustom {

    private final ReactiveMongoTemplate template;

    @Override
    public Mono<Alert> confirmOrCreate(String userId, AlertRequest request) {
        Instant now = Instant.now();
        Query query = Query.query(Criteria.where("line").is(request.line())
                .and("type").is(request.type())
                .and("stationId").is(request.stationId())
                .and("toStationId").is(request.toStationId())
                .and("active").is(true));
        Update update = new Update()
                .addToSet("confirmedBy", userId)
                .pull("deniedBy", userId)
                .set("lastConfirmedAt", now)
                .setOnInsert("createdAt", now);
        return template.findAndModify(query, update,
                FindAndModifyOptions.options().upsert(true).returnNew(true), Alert.class);
    }
}
