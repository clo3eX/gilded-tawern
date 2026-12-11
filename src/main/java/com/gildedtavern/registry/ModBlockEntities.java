package com.gildedtavern.registry;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.blockentity.CuttingBoardBlockEntity;
import com.gildedtavern.blockentity.DiningTableBlockEntity;
import com.gildedtavern.blockentity.DishWasherBlockEntity;
import com.gildedtavern.blockentity.KegBlockEntity;
import com.gildedtavern.blockentity.MenuBoardBlockEntity;
import com.gildedtavern.blockentity.StoveBlockEntity;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, GildedTavernMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TavernSignBlockEntity>> TAVERN_SIGN =
            BLOCK_ENTITIES.register("tavern_sign", () ->
                    BlockEntityType.Builder.of(TavernSignBlockEntity::new, ModBlocks.TAVERN_SIGN.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DiningTableBlockEntity>> DINING_TABLE =
            BLOCK_ENTITIES.register("dining_table", () ->
                    BlockEntityType.Builder.of(DiningTableBlockEntity::new, ModBlocks.DINING_TABLE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CuttingBoardBlockEntity>> CUTTING_BOARD =
            BLOCK_ENTITIES.register("cutting_board", () ->
                    BlockEntityType.Builder.of(CuttingBoardBlockEntity::new, ModBlocks.CUTTING_BOARD.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StoveBlockEntity>> STOVE =
            BLOCK_ENTITIES.register("stove", () ->
                    BlockEntityType.Builder.of(StoveBlockEntity::new, ModBlocks.STOVE.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KegBlockEntity>> KEG =
            BLOCK_ENTITIES.register("keg", () ->
                    BlockEntityType.Builder.of(KegBlockEntity::new, ModBlocks.KEG.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DishWasherBlockEntity>> DISH_WASHER =
            BLOCK_ENTITIES.register("dish_washer", () ->
                    BlockEntityType.Builder.of(DishWasherBlockEntity::new, ModBlocks.DISH_WASHER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MenuBoardBlockEntity>> MENU_BOARD =
            BLOCK_ENTITIES.register("menu_board", () ->
                    BlockEntityType.Builder.of(MenuBoardBlockEntity::new, ModBlocks.MENU_BOARD.get()).build(null));

    private ModBlockEntities() {
    }
}
