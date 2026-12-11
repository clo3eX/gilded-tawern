package com.gildedtavern.registry;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.item.TrayContents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, GildedTavernMod.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TrayContents>> TRAY_CONTENTS =
            DATA_COMPONENTS.registerComponentType("tray_contents", builder -> builder
                    .persistent(TrayContents.CODEC)
                    .networkSynchronized(TrayContents.STREAM_CODEC));

    private ModDataComponents() {
    }
}
