package com.gildedtavern.registry;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.blockentity.CuttingBoardBlockEntity;
import com.gildedtavern.blockentity.DiningTableBlockEntity;
import com.gildedtavern.blockentity.DishWasherBlockEntity;
import com.gildedtavern.blockentity.KegBlockEntity;
import com.gildedtavern.blockentity.MenuBoardBlockEntity;
import com.gildedtavern.blockentity.StoveBlockEntity;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GildedTavernMod.MOD_ID);

    public static final RegistryObject<BlockEntityType<TavernSignBlockEntity>> TAVERN_SIGN =
            BLOCK_ENTITIES.register("tavern_sign", () ->
                    BlockEntityType.Builder.of(TavernSignBlockEntity::new, ModBlocks.TAVERN_SIGN.get()).build(null));

    public static final RegistryObject<BlockEntityType<DiningTableBlockEntity>> DINING_TABLE =
            BLOCK_ENTITIES.register("dining_table", () ->
                    BlockEntityType.Builder.of(DiningTableBlockEntity::new, ModBlocks.DINING_TABLE.get()).build(null));

    public static final RegistryObject<BlockEntityType<CuttingBoardBlockEntity>> CUTTING_BOARD =
            BLOCK_ENTITIES.register("cutting_board", () ->
                    BlockEntityType.Builder.of(CuttingBoardBlockEntity::new, ModBlocks.CUTTING_BOARD.get()).build(null));

    public static final RegistryObject<BlockEntityType<StoveBlockEntity>> STOVE =
            BLOCK_ENTITIES.register("stove", () ->
                    BlockEntityType.Builder.of(StoveBlockEntity::new, ModBlocks.STOVE.get()).build(null));

    public static final RegistryObject<BlockEntityType<KegBlockEntity>> KEG =
            BLOCK_ENTITIES.register("keg", () ->
                    BlockEntityType.Builder.of(KegBlockEntity::new, ModBlocks.KEG.get()).build(null));

    public static final RegistryObject<BlockEntityType<DishWasherBlockEntity>> DISH_WASHER =
            BLOCK_ENTITIES.register("dish_washer", () ->
                    BlockEntityType.Builder.of(DishWasherBlockEntity::new, ModBlocks.DISH_WASHER.get()).build(null));

    public static final RegistryObject<BlockEntityType<MenuBoardBlockEntity>> MENU_BOARD =
            BLOCK_ENTITIES.register("menu_board", () ->
                    BlockEntityType.Builder.of(MenuBoardBlockEntity::new, ModBlocks.MENU_BOARD.get()).build(null));

    private ModBlockEntities() {
    }
}
