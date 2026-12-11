package com.gildedtavern;

import net.minecraftforge.common.ForgeConfigSpec;

public final class GildedTavernConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue WAVE_INTERVAL_TICKS;
    public static final ForgeConfigSpec.IntValue BASE_PATRON_PATIENCE_TICKS;
    public static final ForgeConfigSpec.IntValue MAX_PATRONS_PER_SIGN;
    public static final ForgeConfigSpec.IntValue TAVERN_RADIUS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("tavern");
        WAVE_INTERVAL_TICKS = builder.defineInRange("waveIntervalTicks", 200, 40, 2400);
        BASE_PATRON_PATIENCE_TICKS = builder.defineInRange("basePatronPatienceTicks", 2400, 400, 12000);
        MAX_PATRONS_PER_SIGN = builder.defineInRange("maxPatronsPerSign", 8, 1, 32);
        TAVERN_RADIUS = builder.defineInRange("tavernRadius", 24, 8, 48);
        builder.pop();

        SPEC = builder.build();
    }

    private GildedTavernConfig() {
    }

    public static int waveIntervalTicks() {
        return SPEC.isLoaded() ? WAVE_INTERVAL_TICKS.get() : 200;
    }

    public static int basePatronPatienceTicks() {
        return SPEC.isLoaded() ? BASE_PATRON_PATIENCE_TICKS.get() : 2400;
    }

    public static int maxPatronsPerSign() {
        return SPEC.isLoaded() ? MAX_PATRONS_PER_SIGN.get() : 8;
    }

    public static int tavernRadius() {
        return SPEC.isLoaded() ? TAVERN_RADIUS.get() : 24;
    }
}
