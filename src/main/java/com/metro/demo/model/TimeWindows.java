package com.metro.demo.model;

import java.util.List;

public record TimeWindows(
        List<DayHours> weekday,
        List<DayHours> saturday,
        List<DayHours> sunday
)
{}
