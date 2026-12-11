package com.gildedtavern.entity;

public enum PatronState {
    SEEKING_TABLE,
    WAITING_FOR_ORDER,
    EATING,
    LEAVING_HAPPY,
    LEAVING_ANGRY;

    private static final PatronState[] VALUES = values();

    public static PatronState byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : SEEKING_TABLE;
    }
}
