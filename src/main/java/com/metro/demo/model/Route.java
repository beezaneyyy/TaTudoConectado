package com.metro.demo.model;

import java.util.List;

public record Route(
        int minutes,
        int delay,
        List<String> path
)
{}
