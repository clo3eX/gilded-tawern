package com.gildedtavern.blockentity;

public enum TavernEventType {
    NONE("screen.gilded_tavern.event.none"),
    RUSH_HOUR("screen.gilded_tavern.event.rush_hour"),
    MYSTERY_CRITIC("screen.gilded_tavern.event.mystery_critic");

    private static final TavernEventType[] VALUES = values();
    private final String translationKey;

    TavernEventType(String translationKey) {
        this.translationKey = translationKey;
    }

    public String translationKey() {
        return translationKey;
    }

    public static TavernEventType byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : NONE;
    }
}
