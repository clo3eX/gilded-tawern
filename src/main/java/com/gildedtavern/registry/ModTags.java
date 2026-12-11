package com.gildedtavern.registry;

import com.gildedtavern.GildedTavernMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    private ModTags() {
    }

    public static final class Blocks {
        public static final TagKey<Block> CHAIRS = tag("chairs");
        public static final TagKey<Block> HEAT_SOURCES = tag("heat_sources");
        public static final TagKey<Block> COZY_DECOR = tag("cozy_decor");

        private Blocks() {
        }

        private static TagKey<Block> tag(String name) {
            return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, name));
        }
    }

    public static final class Items {
        public static final TagKey<Item> TAVERN_DISHES = tag("tavern_dishes");

        private Items() {
        }

        private static TagKey<Item> tag(String name) {
            return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(GildedTavernMod.MOD_ID, name));
        }
    }
}
