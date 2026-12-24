package com.metro.demo.model;

import com.metro.demo.model.enums.PaymentEnum;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.sql.Time;
import java.util.List;

@Document("lines")
public record Line(
        @Id String id,
        int number,
        String name,
        String color,
        String operator,
        Hours hours,
        boolean overnightSaturday,
        List<PaymentEnum> payments,
        TimeWindows bikeHours,
        TimeWindows petHours
)
{}