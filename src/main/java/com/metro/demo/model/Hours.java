package com.metro.demo.model;

public record Hours(
        DayHours weekday,
        DayHours saturday,
        DayHours sunday
)
{}
