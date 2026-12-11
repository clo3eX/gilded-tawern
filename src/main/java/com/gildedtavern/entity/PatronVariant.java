package com.gildedtavern.entity;

import com.gildedtavern.GildedTavernMod;
import net.minecraft.resources.ResourceLocation;

public enum PatronVariant {
    ADVENTURER(1.0F, 1, 2, 2400, "entity.gilded_tavern.tavern_patron.adventurer",
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/entity/patron/adventurer.png")),
    MINER(1.1F, 1, 2, 2400, "entity.gilded_tavern.tavern_patron.miner",
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/entity/patron/miner.png")),
    MAGE(1.25F, 2, 3, 2200, "entity.gilded_tavern.tavern_patron.mage",
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/entity/patron/mage.png")),
    FARMER(1.0F, 1, 2, 2800, "entity.gilded_tavern.tavern_patron.farmer",
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/entity/patron/farmer.png")),
    VIP_KNIGHT(2.0F, 2, 3, 2000, "entity.gilded_tavern.tavern_patron.vip_knight",
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/entity/patron/vip_knight.png")),
    MYSTERY_CRITIC(2.5F, 2, 3, 2200, "entity.gilded_tavern.tavern_patron.mystery_critic",
            ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, "textures/entity/patron/mystery_critic.png"));

    private static final PatronVariant[] VALUES = values();

    private final float tipMultiplier;
    private final int minOrder;
    private final int maxOrder;
    private final int basePatience;
    private final String translationKey;
    private final ResourceLocation textureLocation;

    PatronVariant(float tipMultiplier, int minOrder, int maxOrder, int basePatience, String translationKey, ResourceLocation textureLocation) {
        this.tipMultiplier = tipMultiplier;
        this.minOrder = minOrder;
        this.maxOrder = maxOrder;
        this.basePatience = basePatience;
        this.translationKey = translationKey;
        this.textureLocation = textureLocation;
    }

    public float tipMultiplier() {
        return tipMultiplier;
    }

    public int minOrder() {
        return minOrder;
    }

    public int maxOrder() {
        return maxOrder;
    }

    public int basePatience() {
        return basePatience;
    }

    public String translationKey() {
        return translationKey;
    }

    public ResourceLocation textureLocation() {
        return textureLocation;
    }

    public static PatronVariant byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : ADVENTURER;
    }
}
