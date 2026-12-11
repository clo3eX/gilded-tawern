package com.gildedtavern.registry;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.entity.CopperBusboyEntity;
import com.gildedtavern.entity.TavernPatronEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, GildedTavernMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<TavernPatronEntity>> TAVERN_PATRON =
            ENTITY_TYPES.register("tavern_patron", () -> EntityType.Builder.of(TavernPatronEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build("tavern_patron"));

    public static final DeferredHolder<EntityType<?>, EntityType<CopperBusboyEntity>> COPPER_BUSBOY =
            ENTITY_TYPES.register("copper_busboy", () -> EntityType.Builder.of(CopperBusboyEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.25F)
                    .clientTrackingRange(10)
                    .build("copper_busboy"));

    private ModEntities() {
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(TAVERN_PATRON.get(), TavernPatronEntity.createAttributes().build());
        event.put(COPPER_BUSBOY.get(), CopperBusboyEntity.createAttributes().build());
    }
}
