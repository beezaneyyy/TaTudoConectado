package com.metro.demo.repository;

import com.metro.demo.model.AlertPush;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface AlertPushRepository extends ReactiveMongoRepository<AlertPush, String> {
}
