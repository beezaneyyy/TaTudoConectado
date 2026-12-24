package com.metro.demo.model;

import java.util.List;

public record OsrmTable(
        String code,
        List<List<Double>> durations
)
{}
