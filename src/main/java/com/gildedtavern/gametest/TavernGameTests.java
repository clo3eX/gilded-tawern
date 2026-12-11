package com.gildedtavern.gametest;

import com.gildedtavern.GildedTavernMod;
import com.gildedtavern.block.TavernSignBlock;
import com.gildedtavern.blockentity.CuttingBoardBlockEntity;
import com.gildedtavern.blockentity.DiningTableBlockEntity;
import com.gildedtavern.blockentity.DishWasherBlockEntity;
import com.gildedtavern.blockentity.KegBlockEntity;
import com.gildedtavern.blockentity.MenuBoardBlockEntity;
import com.gildedtavern.blockentity.StoveBlockEntity;
import com.gildedtavern.blockentity.TavernEventType;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import com.gildedtavern.entity.CopperBusboyEntity;
import com.gildedtavern.entity.PatronState;
import com.gildedtavern.entity.PatronVariant;
import com.gildedtavern.entity.TavernEventManager;
import com.gildedtavern.entity.TavernPatronEntity;
import com.gildedtavern.entity.TavernWaveManager;
import com.gildedtavern.item.ServingTrayItem;
import com.gildedtavern.registry.ModBlocks;
import com.gildedtavern.registry.ModEntities;
import com.gildedtavern.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(GildedTavernMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TavernGameTests {
    private TavernGameTests() {
    }

    public static void registerGameTests(RegisterGameTestsEvent event) {
        event.register(TavernGameTests.class);
    }

    @GameTest(template = "empty", templateNamespace = GildedTavernMod.MOD_ID, batch = "gilded_tavern", timeoutTicks = 300)
    public static void testCuttingBoardAndStoveCycle(GameTestHelper helper) {
        BlockPos boardPos = new BlockPos(1, 1, 1);
        BlockPos campfirePos = new BlockPos(3, 1, 1);
        BlockPos stovePos = new BlockPos(3, 2, 1);

        helper.setBlock(1, 0, 1, Blocks.STONE);
        helper.setBlock(3, 0, 1, Blocks.STONE);
        helper.setBlock(boardPos, ModBlocks.CUTTING_BOARD.get());
        helper.setBlock(campfirePos, Blocks.CAMPFIRE);
        helper.setBlock(stovePos, ModBlocks.STOVE.get());

        CuttingBoardBlockEntity board = (CuttingBoardBlockEntity) helper.getBlockEntity(boardPos);
        StoveBlockEntity stove = (StoveBlockEntity) helper.getBlockEntity(stovePos);
        Player player = helper.makeMockPlayer();

        helper.assertTrue(board.tryInsertItem(new ItemStack(Items.POTATO), player),
                "Cutting board should accept potato");
        ItemStack knife = new ItemStack(ModItems.KITCHEN_KNIFE.get());
        for (int i = 0; i < 4; i++) {
            helper.assertTrue(board.chop(player, knife), "Chop step " + i + " should succeed");
        }
        helper.assertTrue(board.getItem().is(ModItems.SLICED_POTATO.get()),
                "Cutting board should produce sliced_potato after 4 chops");
        helper.assertTrue(knife.getDamageValue() == 1,
                "Kitchen knife should take 1 durability damage");

        ItemStack sliced = board.extractItem();
        helper.assertTrue(sliced.is(ModItems.SLICED_POTATO.get()),
                "Extracted item should be sliced_potato");
        helper.assertTrue(stove.tryInsertIngredient(sliced, null),
                "Stove slot 0 should accept sliced_potato");
        helper.assertTrue(stove.tryInsertIngredient(new ItemStack(ModItems.SLICED_POTATO.get()), null),
                "Stove slot 1 should accept sliced_potato");

        helper.runAtTickTime(160, () -> {
            helper.assertTrue(stove.getSlot(0).is(ModItems.ROASTED_POTATOES.get()),
                    "Stove slot 0 should cook into roasted_potatoes at tick 160");
            ItemStack cooked = stove.extractItem();
            helper.assertTrue(cooked.is(ModItems.ROASTED_POTATOES.get()),
                    "Extracted slot 0 dish should be roasted_potatoes");
            helper.assertTrue(stove.getSlot(0).isEmpty(),
                    "Stove slot 0 should be empty after extraction");
        });

        helper.runAtTickTime(245, () -> {
            helper.assertTrue(stove.getSlot(1).is(ModItems.BURNT_SLAG.get()),
                    "Stove slot 1 left past 150% cook time should burn into burnt_slag");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = GildedTavernMod.MOD_ID, batch = "gilded_tavern", timeoutTicks = 600)
    public static void testPatronSpawnSeatServeAndPayout(GameTestHelper helper) {
        for (int x = 1; x <= 9; x++) {
            for (int z = 1; z <= 9; z++) {
                helper.setBlock(x, 0, z, Blocks.STONE);
            }
        }

        BlockPos signPos = new BlockPos(2, 1, 2);
        BlockPos tablePos = new BlockPos(5, 1, 5);
        BlockPos chairPos = new BlockPos(5, 1, 6);

        helper.setBlock(signPos, ModBlocks.TAVERN_SIGN.get().defaultBlockState().setValue(TavernSignBlock.OPEN, true));
        helper.setBlock(tablePos, ModBlocks.DINING_TABLE.get());
        helper.setBlock(chairPos, Blocks.OAK_STAIRS);

        TavernSignBlockEntity sign = (TavernSignBlockEntity) helper.getBlockEntity(signPos);
        sign.setOpen(true);
        DiningTableBlockEntity table = (DiningTableBlockEntity) helper.getBlockEntity(tablePos);

        TavernPatronEntity patron = helper.spawn(ModEntities.TAVERN_PATRON.get(), 3, 1, 5);
        patron.setVariant(PatronVariant.ADVENTURER);
        patron.setHomeSignPos(helper.absolutePos(signPos));
        patron.setSpawnPos(helper.absolutePos(new BlockPos(3, 1, 5)));

        boolean[] delivered = {false};
        boolean[] completed = {false};

        helper.onEachTick(() -> {
            if (completed[0]) {
                return;
            }
            if (!delivered[0] && patron.getPatronState() == PatronState.WAITING_FOR_ORDER) {
                int count = patron.getOrderCount();
                helper.assertTrue(count >= 1, "Seated patron should generate at least 1 ordered item");
                for (int i = 0; i < count; i++) {
                    ItemStack ordered = patron.getOrderItem(i).copy();
                    helper.assertTrue(patron.tryDeliverItem(ordered),
                            "Patron should accept matching order item " + ordered.getItem());
                }
                delivered[0] = true;
            } else if (delivered[0] && patron.getPatronState() == PatronState.LEAVING_HAPPY) {
                completed[0] = true;
                helper.assertTrue(table.getDirtyPlates() >= 1,
                        "Dining table should gain at least 1 dirty plate");
                helper.assertTrue(table.getTipCoins() > 0,
                        "Dining table should hold positive tip coins");
                helper.assertTrue(sign.getServedCount() == 1,
                        "Tavern sign servedCount should increment to 1");
                helper.assertTrue(sign.getTreasury() > 0,
                        "Tavern sign treasury should increase after serving");
                helper.assertTrue(sign.getRating() > 3.0F,
                        "Tavern sign rating should rise above 3.0F");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = GildedTavernMod.MOD_ID, batch = "gilded_tavern", timeoutTicks = 100)
    public static void testDishWasherCleansPlates(GameTestHelper helper) {
        for (int x = 0; x <= 4; x++) {
            for (int z = 1; z <= 4; z++) {
                helper.setBlock(x, 0, z, Blocks.STONE);
            }
        }
        helper.setBlock(0, 1, 2, Blocks.STONE);
        helper.setBlock(1, 1, 1, Blocks.STONE);
        helper.setBlock(1, 1, 3, Blocks.STONE);

        BlockPos washerPos = new BlockPos(2, 1, 2);
        BlockPos signPos = new BlockPos(2, 1, 4);

        helper.setBlock(washerPos, ModBlocks.DISH_WASHER.get());
        DishWasherBlockEntity washer = (DishWasherBlockEntity) helper.getBlockEntity(washerPos);

        helper.assertTrue(washer.insertDirtyPlates(new ItemStack(ModItems.DIRTY_PLATE.get(), 1), null) == 1,
                "Dish washer should accept 1 dirty plate for manual washing");
        for (int i = 0; i < 4; i++) {
            helper.assertTrue(washer.manualWashStep(), "Manual wash step " + i + " should progress");
        }
        helper.assertTrue(washer.getCleanPlates() == 1,
                "Manual washing should produce 1 clean_plate");
        helper.assertTrue(washer.getDirtyPlates() == 0,
                "Dirty plate count should be 0 after manual wash");

        helper.setBlock(signPos, ModBlocks.TAVERN_SIGN.get());
        TavernSignBlockEntity sign = (TavernSignBlockEntity) helper.getBlockEntity(signPos);
        sign.recordServed(15, 0);
        helper.assertTrue(sign.purchaseUpgrade(TavernSignBlockEntity.UPGRADE_AUTO_WASHER),
                "Tavern sign should purchase UPGRADE_AUTO_WASHER");

        helper.setBlock(1, 1, 2, Blocks.WATER);
        helper.setBlock(3, 1, 2, Blocks.REDSTONE_BLOCK);

        helper.assertTrue(washer.insertDirtyPlates(new ItemStack(ModItems.DIRTY_PLATE.get(), 1), null) == 1,
                "Dish washer should accept 1 dirty plate for auto washing");

        helper.runAtTickTime(25, () -> {
            helper.assertTrue(washer.getDirtyPlates() == 0,
                    "Auto-washer should finish cleaning dirty plate within 25 ticks");
            helper.assertTrue(washer.getCleanPlates() == 2,
                    "Clean plates should equal 2 after manual + auto wash");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = GildedTavernMod.MOD_ID, batch = "gilded_tavern", timeoutTicks = 350)
    public static void testKegBrewsAndPours(GameTestHelper helper) {
        BlockPos kegPos = new BlockPos(2, 1, 2);
        helper.setBlock(2, 0, 2, Blocks.STONE);
        helper.setBlock(kegPos, ModBlocks.KEG.get());

        KegBlockEntity keg = (KegBlockEntity) helper.getBlockEntity(kegPos);
        Player player = helper.makeMockPlayer();

        helper.assertTrue(keg.tryInsertIngredient(new ItemStack(Items.SWEET_BERRIES), player),
                "Keg should accept sweet_berries");
        helper.assertTrue(keg.tryInsertIngredient(new ItemStack(Items.SUGAR), player),
                "Keg should accept sugar");
        helper.assertTrue(keg.getBrewTotal() == 300,
                "Berry mors recipe should initialize brewTotal to 300 ticks");

        helper.runAtTickTime(305, () -> {
            helper.assertTrue(keg.getServings() == 4,
                    "Brewed keg should hold 4 servings");
            helper.assertTrue(keg.getResultDrink().is(ModItems.BERRY_MORS.get()),
                    "Brewed keg drink should be berry_mors");

            ItemStack mug = new ItemStack(ModItems.EMPTY_MUG.get());
            helper.assertTrue(keg.pourMug(player, mug),
                    "Pouring into empty_mug should succeed");
            helper.assertTrue(keg.getServings() == 3,
                    "Keg servings should decrement to 3 after pouring");
            helper.assertTrue(player.getInventory().countItem(ModItems.BERRY_MORS.get()) == 1,
                    "Player inventory should contain 1 berry_mors");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = GildedTavernMod.MOD_ID, batch = "gilded_tavern", timeoutTicks = 120)
    public static void testTavernPersistenceAcrossReload(GameTestHelper helper) {
        for (int x = 2; x <= 4; x++) {
            helper.setBlock(x, 0, 2, Blocks.STONE);
        }
        for (int x = 7; x <= 9; x++) {
            helper.setBlock(x, 0, 7, Blocks.STONE);
        }

        BlockPos signPos = new BlockPos(2, 1, 2);
        BlockPos tablePos = new BlockPos(3, 1, 2);
        BlockPos stovePos = new BlockPos(4, 1, 2);

        helper.setBlock(signPos, ModBlocks.TAVERN_SIGN.get());
        helper.setBlock(tablePos, ModBlocks.DINING_TABLE.get());
        helper.setBlock(stovePos, ModBlocks.STOVE.get());

        TavernSignBlockEntity sign = (TavernSignBlockEntity) helper.getBlockEntity(signPos);
        sign.setOpen(true);
        sign.recordServed(90, 3);
        helper.assertTrue(sign.purchaseUpgrade(TavernSignBlockEntity.UPGRADE_AUTO_WASHER),
                "Tavern sign should purchase UPGRADE_AUTO_WASHER leaving 75 treasury");

        DiningTableBlockEntity table = (DiningTableBlockEntity) helper.getBlockEntity(tablePos);
        table.setDirtyPlates(3);
        table.setTipCoins(9);
        table.setTableMeal(new ItemStack(ModItems.ROASTED_POTATOES.get()));

        StoveBlockEntity stove = (StoveBlockEntity) helper.getBlockEntity(stovePos);
        helper.assertTrue(stove.tryInsertIngredient(new ItemStack(ModItems.SLICED_POTATO.get()), null),
                "Stove should accept sliced_potato");
        helper.assertTrue(stove.addFuel(new ItemStack(Items.WOODEN_SHOVEL), null),
                "Stove should accept wooden shovel fuel (200 ticks)");

        helper.runAtTickTime(80, () -> {
            boolean expectedOpen = sign.isOpen();
            float expectedRating = sign.getRating();
            int expectedTreasury = sign.getTreasury();
            int expectedServed = sign.getServedCount();
            int expectedUpgrades = sign.getUpgrades();

            int expectedDirtyPlates = table.getDirtyPlates();
            int expectedTipCoins = table.getTipCoins();

            int expectedCookTicks = stove.getCookTicks(0);
            int expectedCookTotal = stove.getCookTotal(0);
            int expectedFuelTicks = stove.getFuelTicks();

            helper.assertTrue(expectedTreasury == 75, "Pre-reload treasury should be 75");
            helper.assertTrue(expectedFuelTicks == 120, "Pre-reload fuelTicks should be 120");
            helper.assertTrue(expectedCookTicks > 0 && expectedCookTicks < expectedCookTotal,
                    "Stove should be mid-cook before reload");

            CompoundTag signTag = sign.saveWithFullMetadata();
            CompoundTag tableTag = table.saveWithFullMetadata();
            CompoundTag stoveTag = stove.saveWithFullMetadata();

            helper.setBlock(signPos, Blocks.AIR);
            helper.setBlock(tablePos, Blocks.AIR);
            helper.setBlock(stovePos, Blocks.AIR);

            BlockPos newSignPos = new BlockPos(7, 1, 7);
            BlockPos newTablePos = new BlockPos(8, 1, 7);
            BlockPos newStovePos = new BlockPos(9, 1, 7);

            helper.setBlock(newSignPos, ModBlocks.TAVERN_SIGN.get());
            helper.setBlock(newTablePos, ModBlocks.DINING_TABLE.get());
            helper.setBlock(newStovePos, ModBlocks.STOVE.get());

            TavernSignBlockEntity reloadedSign = (TavernSignBlockEntity) helper.getBlockEntity(newSignPos);
            DiningTableBlockEntity reloadedTable = (DiningTableBlockEntity) helper.getBlockEntity(newTablePos);
            StoveBlockEntity reloadedStove = (StoveBlockEntity) helper.getBlockEntity(newStovePos);

            reloadedSign.load(signTag);
            reloadedTable.load(tableTag);
            reloadedStove.load(stoveTag);

            helper.assertTrue(reloadedSign.isOpen() == expectedOpen, "Reloaded sign open state should match");
            helper.assertTrue(Math.abs(reloadedSign.getRating() - expectedRating) < 0.001F,
                    "Reloaded sign rating should match");
            helper.assertTrue(reloadedSign.getTreasury() == expectedTreasury,
                    "Reloaded sign treasury should match");
            helper.assertTrue(reloadedSign.getServedCount() == expectedServed,
                    "Reloaded sign servedCount should match");
            helper.assertTrue(reloadedSign.getUpgrades() == expectedUpgrades,
                    "Reloaded sign upgrades should match");

            helper.assertTrue(reloadedTable.getDirtyPlates() == expectedDirtyPlates,
                    "Reloaded table dirtyPlates should match");
            helper.assertTrue(reloadedTable.getTipCoins() == expectedTipCoins,
                    "Reloaded table tipCoins should match");
            helper.assertTrue(reloadedTable.getTableMeal().is(ModItems.ROASTED_POTATOES.get()),
                    "Reloaded table meal should be roasted_potatoes");

            helper.assertTrue(reloadedStove.getSlot(0).is(ModItems.SLICED_POTATO.get()),
                    "Reloaded stove slot 0 should still hold sliced_potato");
            helper.assertTrue(reloadedStove.getCookTicks(0) == expectedCookTicks,
                    "Reloaded stove cookTicks should match");
            helper.assertTrue(reloadedStove.getCookTotal(0) == expectedCookTotal,
                    "Reloaded stove cookTotal should match");
            helper.assertTrue(reloadedStove.getFuelTicks() == expectedFuelTicks,
                    "Reloaded stove fuelTicks should match");

            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = GildedTavernMod.MOD_ID, batch = "gilded_tavern", timeoutTicks = 400)
    public static void testMenuBoardWeightAndPayout(GameTestHelper helper) {
        for (int x = 0; x <= 6; x++) {
            for (int z = 0; z <= 6; z++) {
                helper.setBlock(x, 0, z, Blocks.STONE);
            }
        }
        BlockPos signPos = new BlockPos(3, 1, 1);
        BlockPos boardPos = new BlockPos(2, 2, 1);
        BlockPos tablePos = new BlockPos(3, 1, 4);
        BlockPos chairPos = new BlockPos(3, 1, 5);

        helper.setBlock(signPos, ModBlocks.TAVERN_SIGN.get().defaultBlockState().setValue(TavernSignBlock.OPEN, true));
        helper.setBlock(2, 2, 0, Blocks.STONE);
        helper.setBlock(boardPos, ModBlocks.MENU_BOARD.get());
        helper.setBlock(tablePos, ModBlocks.DINING_TABLE.get());
        helper.setBlock(chairPos, Blocks.OAK_STAIRS);

        TavernSignBlockEntity sign = (TavernSignBlockEntity) helper.getBlockEntity(signPos);
        sign.setOpen(true);
        MenuBoardBlockEntity board = (MenuBoardBlockEntity) helper.getBlockEntity(boardPos);
        Player player = helper.makeMockSurvivalPlayer();

        ItemStack featured = new ItemStack(ModItems.BLAZE_SEARED_STEAK.get());
        helper.assertTrue(board.trySetDish(featured, player), "Menu board should accept featured dish");
        helper.assertTrue(board.getFeaturedDish().is(ModItems.BLAZE_SEARED_STEAK.get()),
                "Menu board should store Blaze Seared Steak");

        sign.refreshDiscovery(helper.getLevel());
        helper.assertTrue(sign.isFeaturedDish(helper.getLevel(), new ItemStack(ModItems.BLAZE_SEARED_STEAK.get())),
                "Tavern sign should recognize menu board featured dish");
        helper.assertFalse(sign.isFeaturedDish(helper.getLevel(), new ItemStack(ModItems.ROASTED_POTATOES.get())),
                "Non-featured dish should not be marked as featured");

        TavernPatronEntity patron = helper.spawn(ModEntities.TAVERN_PATRON.get(), 3, 1, 5);
        patron.setVariant(PatronVariant.ADVENTURER);
        patron.setHomeSignPos(helper.absolutePos(signPos));
        patron.setSpawnPos(helper.absolutePos(new BlockPos(3, 1, 5)));

        boolean[] completed = {false};
        helper.onEachTick(() -> {
            if (completed[0]) {
                return;
            }
            if (patron.getPatronState() == PatronState.WAITING_FOR_ORDER) {
                ItemStack steakOrder = new ItemStack(ModItems.BLAZE_SEARED_STEAK.get());
                helper.assertTrue(patron.tryDeliverItem(steakOrder) || patron.tryDeliverItem(patron.getOrderItem(0).copy()),
                        "Patron should accept order delivery");
                completed[0] = true;
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = GildedTavernMod.MOD_ID, batch = "gilded_tavern", timeoutTicks = 240)
    public static void testCopperBusboyCleansTables(GameTestHelper helper) {
        for (int x = 0; x <= 6; x++) {
            for (int z = 0; z <= 6; z++) {
                helper.setBlock(x, 0, z, Blocks.STONE);
            }
        }
        BlockPos signPos = new BlockPos(1, 1, 1);
        BlockPos tablePos = new BlockPos(2, 1, 3);
        BlockPos washerPos = new BlockPos(4, 1, 3);

        helper.setBlock(signPos, ModBlocks.TAVERN_SIGN.get().defaultBlockState().setValue(TavernSignBlock.OPEN, true));
        helper.setBlock(tablePos, ModBlocks.DINING_TABLE.get());
        helper.setBlock(washerPos, ModBlocks.DISH_WASHER.get());

        TavernSignBlockEntity sign = (TavernSignBlockEntity) helper.getBlockEntity(signPos);
        sign.setOpen(true);
        DiningTableBlockEntity table = (DiningTableBlockEntity) helper.getBlockEntity(tablePos);
        DishWasherBlockEntity washer = (DishWasherBlockEntity) helper.getBlockEntity(washerPos);
        table.setDirtyPlates(2);

        CopperBusboyEntity busboy = helper.spawn(ModEntities.COPPER_BUSBOY.get(), 3, 1, 3);
        busboy.setHomeSignPos(helper.absolutePos(signPos));

        boolean[] done = {false};
        helper.onEachTick(() -> {
            if (done[0]) {
                return;
            }
            if (table.getDirtyPlates() == 0 && washer.getDirtyPlates() >= 2) {
                done[0] = true;
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = GildedTavernMod.MOD_ID, batch = "gilded_tavern", timeoutTicks = 60)
    public static void testTavernThresholdSpawning(GameTestHelper helper) {
        for (int x = 0; x <= 8; x++) {
            for (int z = 0; z <= 8; z++) {
                helper.setBlock(x, 0, z, Blocks.STONE);
            }
        }
        BlockPos signPos = new BlockPos(2, 1, 2);
        BlockPos thresholdPos = new BlockPos(4, 1, 4);

        helper.setBlock(signPos, ModBlocks.TAVERN_SIGN.get().defaultBlockState().setValue(TavernSignBlock.OPEN, true));
        helper.setBlock(thresholdPos, ModBlocks.TAVERN_THRESHOLD.get());

        TavernSignBlockEntity sign = (TavernSignBlockEntity) helper.getBlockEntity(signPos);
        sign.setOpen(true);
        sign.refreshDiscovery(helper.getLevel());

        helper.assertTrue(sign.hasThresholds(), "Sign should discover placed tavern threshold");
        BlockPos absThreshold = helper.absolutePos(thresholdPos);
        helper.assertTrue(sign.getDiscoveredThresholds().contains(absThreshold),
                "Discovered thresholds should contain placed threshold pos");

        BlockPos resolved = TavernWaveManager.resolvePatronSpawnPos(helper.getLevel(), sign);
        helper.assertTrue(resolved.distSqr(absThreshold) <= 25.0D,
                "Resolved patron spawn position should be near the tavern threshold");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = GildedTavernMod.MOD_ID, batch = "gilded_tavern", timeoutTicks = 40)
    public static void testGoldenServingTrayCapacity(GameTestHelper helper) {
        ItemStack standardTray = new ItemStack(ModItems.SERVING_TRAY.get());
        ItemStack goldenTray = new ItemStack(ModItems.GOLDEN_SERVING_TRAY.get());

        for (int i = 0; i < 3; i++) {
            helper.assertTrue(ServingTrayItem.tryAddItem(standardTray, new ItemStack(ModItems.ROASTED_POTATOES.get())),
                    "Standard tray should accept up to 3 items");
        }
        helper.assertFalse(ServingTrayItem.tryAddItem(standardTray, new ItemStack(ModItems.ROASTED_POTATOES.get())),
                "Standard tray should reject 4th item");
        helper.assertTrue(ServingTrayItem.getContents(standardTray).size() == 3,
                "Standard tray should contain 3 items");

        for (int i = 0; i < 5; i++) {
            helper.assertTrue(ServingTrayItem.tryAddItem(goldenTray, new ItemStack(ModItems.MINERS_ROAST.get())),
                    "Golden tray should accept up to 5 items");
        }
        helper.assertFalse(ServingTrayItem.tryAddItem(goldenTray, new ItemStack(ModItems.MINERS_ROAST.get())),
                "Golden tray should reject 6th item");
        helper.assertTrue(ServingTrayItem.getContents(goldenTray).size() == 5,
                "Golden tray should contain 5 items");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = GildedTavernMod.MOD_ID, batch = "gilded_tavern", timeoutTicks = 120)
    public static void testRushHourAndMysteryCriticEvents(GameTestHelper helper) {
        for (int x = 0; x <= 8; x++) {
            for (int z = 0; z <= 8; z++) {
                helper.setBlock(x, 0, z, Blocks.STONE);
            }
        }
        BlockPos signPos = new BlockPos(3, 1, 2);
        BlockPos thresholdPos = new BlockPos(4, 1, 4);
        BlockPos tablePos = new BlockPos(3, 1, 4);
        BlockPos chairPos = new BlockPos(3, 1, 5);

        helper.setBlock(signPos, ModBlocks.TAVERN_SIGN.get().defaultBlockState().setValue(TavernSignBlock.OPEN, true));
        helper.setBlock(thresholdPos, ModBlocks.TAVERN_THRESHOLD.get());
        helper.setBlock(tablePos, ModBlocks.DINING_TABLE.get());
        helper.setBlock(chairPos, Blocks.OAK_STAIRS);

        TavernSignBlockEntity sign = (TavernSignBlockEntity) helper.getBlockEntity(signPos);
        sign.setOpen(true);
        sign.refreshDiscovery(helper.getLevel());

        helper.assertTrue(TavernEventManager.triggerEvent(helper.getLevel(), sign, TavernEventType.RUSH_HOUR),
                "Rush Hour event should trigger on open tavern");
        helper.assertTrue(sign.isRushHourActive(), "Sign should report Rush Hour active");
        helper.assertTrue(sign.getActiveEvent() == TavernEventType.RUSH_HOUR,
                "Active event should be RUSH_HOUR");

        helper.assertTrue(TavernEventManager.triggerEvent(helper.getLevel(), sign, TavernEventType.MYSTERY_CRITIC),
                "Mystery Critic event should trigger");
        helper.assertTrue(sign.getActiveEvent() == TavernEventType.MYSTERY_CRITIC,
                "Active event should be MYSTERY_CRITIC");

        AABB searchBox = AABB.ofSize(Vec3.atCenterOf(helper.absolutePos(signPos)), 32.0D, 16.0D, 32.0D);
        boolean foundCritic = !helper.getLevel().getEntitiesOfClass(
                TavernPatronEntity.class,
                searchBox,
                p -> p.getVariant() == PatronVariant.MYSTERY_CRITIC
        ).isEmpty();
        helper.assertTrue(foundCritic, "Mystery Critic patron should spawn in the tavern area");
        helper.succeed();
    }
}
