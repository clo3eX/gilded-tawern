package com.gildedtavern.registry;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.menu.TavernSignMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, GildedTavernMod.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<TavernSignMenu>> TAVERN_SIGN_MENU =
            MENUS.register("tavern_sign", () -> IMenuTypeExtension.create(TavernSignMenu::new));

    private ModMenus() {
    }
}
