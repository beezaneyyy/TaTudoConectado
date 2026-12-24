package com.metro.demo.repository;

import com.metro.demo.model.Tour;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface TourRepository extends ReactiveMongoRepository<Tour, String> {
}
