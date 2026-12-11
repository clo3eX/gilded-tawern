package com.gildedtavern.registry;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.entity.CopperBusboyEntity;
import com.gildedtavern.entity.TavernPatronEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GildedTavernMod.MOD_ID);

    public static final RegistryObject<EntityType<TavernPatronEntity>> TAVERN_PATRON =
            ENTITY_TYPES.register("tavern_patron", () -> EntityType.Builder.of(TavernPatronEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build("tavern_patron"));

    public static final RegistryObject<EntityType<CopperBusboyEntity>> COPPER_BUSBOY =
            ENTITY_TYPES.register("copper_busboy", () -> EntityType.Builder.of(CopperBusboyEntity::new, MobCategory.MISC)
                    .sized(0.55F, 0.95F)
                    .clientTrackingRange(10)
                    .build("copper_busboy"));

    private ModEntities() {
    }

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(TAVERN_PATRON.get(), TavernPatronEntity.createAttributes().build());
        event.put(COPPER_BUSBOY.get(), CopperBusboyEntity.createAttributes().build());
    }
}
