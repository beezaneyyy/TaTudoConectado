package com.metro.demo.util;

import com.metro.demo.model.DayHours;
import com.metro.demo.model.TimeWindows;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Stream;

@Component
public class LineUtil {

    private List<DayHours> today(TimeWindows windows, DayOfWeek day) {
        return switch (day) {
            case SATURDAY -> windows.saturday();
            case SUNDAY -> windows.sunday();
            default -> windows.weekday();
        };
    }

    private boolean inside(DayHours window, LocalTime now) {
        LocalTime open = LocalTime.parse(window.open());
        LocalTime close = LocalTime.parse(window.close());
        return !now.isBefore(open) && (close.equals(LocalTime.MIDNIGHT) || now.isBefore(close));
    }

    public boolean allowed(TimeWindows windows, ZonedDateTime now) {
        List<DayHours> todayWindows = today(windows, now.getDayOfWeek());
        LocalTime time = now.toLocalTime();
        return Stream.ofNullable(todayWindows)
                .flatMap(List::stream)
                .anyMatch(window -> inside(window, time));
    }
}
