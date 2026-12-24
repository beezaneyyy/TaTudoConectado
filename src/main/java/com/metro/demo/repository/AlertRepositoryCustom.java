package com.metro.demo.repository;

import com.metro.demo.model.Alert;
import com.metro.demo.model.request.AlertRequest;
import reactor.core.publisher.Mono;

public interface AlertRepositoryCustom {

    Mono<Alert> confirmOrCreate(String userId, AlertRequest request);
}
