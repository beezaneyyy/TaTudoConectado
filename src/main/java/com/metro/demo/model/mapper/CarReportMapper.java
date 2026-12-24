package com.metro.demo.model.mapper;

import com.metro.demo.model.CarReport;
import com.metro.demo.model.enums.CarLoadEnum;
import com.metro.demo.model.enums.LineEnum;
import com.metro.demo.model.request.CarReportRequest;
import com.metro.demo.model.response.CarStatusResponse;
import com.metro.demo.model.response.CarsResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Component
public class CarReportMapper {

    public CarReport toReport(String userId, CarReportRequest request) {
        return CarReport.builder()
                .userId(userId)
                .line(request.line())
                .stationId(request.stationId())
                .car(request.car())
                .load(request.load())
                .reportedAt(Instant.now())
                .build();
    }

    public CarReport updateReport(CarReport report, CarReportRequest request) {
        return report.toBuilder()
                .load(request.load())
                .reportedAt(Instant.now())
                .build();
    }

    public CarsResponse toResponse(LineEnum line, String stationId, List<CarReport> reports) {
        List<CarStatusResponse> cars = reports.stream()
                .collect(Collectors.groupingBy(CarReport::car, TreeMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(entry -> toCarStatus(entry.getKey(), entry.getValue()))
                .toList();

        return new CarsResponse(line, stationId, cars);
    }

    private CarStatusResponse toCarStatus(int car, List<CarReport> reports) {
        double average = reports.stream().mapToInt(report -> report.load().ordinal()).sum() / (double) reports.size();
        CarLoadEnum load = CarLoadEnum.values()[(int) Math.round(average)];
        return new CarStatusResponse(car, load, reports.size());
    }
}