package com.gildedtavern.registry;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.menu.TavernSignMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, GildedTavernMod.MOD_ID);

    public static final RegistryObject<MenuType<TavernSignMenu>> TAVERN_SIGN_MENU =
            MENUS.register("tavern_sign", () -> IForgeMenuType.create(TavernSignMenu::new));

    private ModMenus() {
    }
}
