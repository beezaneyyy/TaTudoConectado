package com.metro.demo.config;

import com.metro.demo.model.Alert;
import com.metro.demo.model.Line;
import com.metro.demo.model.Station;
import com.metro.demo.model.Tour;
import com.metro.demo.repository.LineRepository;
import com.metro.demo.repository.StationRepository;
import com.metro.demo.repository.TourRepository;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.index.CompoundIndexDefinition;
import org.springframework.data.mongodb.core.index.PartialIndexFilter;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Component
@RequiredArgsConstructor
public class StationLoader implements ApplicationRunner {

    @Value("classpath:data/stations.json")
    private Resource stationsFile;

    @Value("classpath:data/lines.json")
    private Resource linesFile;

    @Value("classpath:data/tours.json")
    private Resource toursFile;

    private final LineRepository lineRepository;

    private final StationRepository repository;

    private final TourRepository tourRepository;

    private final JsonMapper jsonMapper;

    private final ReactiveMongoTemplate template;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        template.indexOps(Alert.class)
                .createIndex(new CompoundIndexDefinition(new Document()
                        .append("line", 1)
                        .append("type", 1)
                        .append("stationId", 1)
                        .append("toStationId", 1))
                        .unique()
                        .partial(PartialIndexFilter.of(Criteria.where("active").is(true))))
                .block();


        List<Station> stations = jsonMapper.readValue(stationsFile.getInputStream(), new TypeReference<List<Station>>() {});
        repository.saveAll(stations).blockLast();

        List<Line> lines = jsonMapper.readValue(linesFile.getInputStream(), new TypeReference<List<Line>>() {});
        lineRepository.saveAll(lines).blockLast();

        List<Tour> tours = jsonMapper.readValue(toursFile.getInputStream(), new TypeReference<List<Tour>>() {});
        tourRepository.saveAll(tours).blockLast();
    }
}