package com.gildedtavern.blockentity;

public enum TavernEventType {
    NONE(0, "event.gilded_tavern.none"),
    RUSH_HOUR(1, "event.gilded_tavern.rush_hour"),
    MYSTERY_CRITIC(2, "event.gilded_tavern.mystery_critic");

    private final int id;
    private final String translationKey;

    TavernEventType(int id, String translationKey) {
        this.id = id;
        this.translationKey = translationKey;
    }

    public int id() {
        return id;
    }

    public String translationKey() {
        return translationKey;
    }

    public static TavernEventType byId(int id) {
        for (TavernEventType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        return NONE;
    }
}
