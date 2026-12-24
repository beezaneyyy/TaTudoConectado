package com.metro.demo.model.enums;

public enum AlertTypeEnum {
    TOILET_CLOSED(0),
    AIR_CONDITIONING(0),
    ESCALATOR_OUT(0),
    ELEVATOR_OUT(0),
    CROWDED(2),
    GATE_PROBLEM(3),
    SLOW(4),
    FAULTY_DOOR(5),
    TRACK_BLOCKED(10),
    STOPPED(12),
    FLOODING(12),
    POWER_OUTAGE(15);

    private final int penalty;

    AlertTypeEnum(int penalty) {
        this.penalty = penalty;
    }

    public int penalty() {
        return penalty;
    }
}