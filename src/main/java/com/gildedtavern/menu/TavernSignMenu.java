package com.gildedtavern.menu;

import com.gildedtavern.blockentity.TavernEventType;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import com.gildedtavern.registry.ModBlocks;
import com.gildedtavern.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public class TavernSignMenu extends AbstractContainerMenu {
    public static final int DATA_COUNT = 9;

    private final BlockPos signPos;
    private final ContainerData data;
    private final ContainerLevelAccess access;

    public TavernSignMenu(int containerId, Inventory playerInventory, FriendlyByteBuf buf) {
        this(containerId, playerInventory, buf.readBlockPos(), new SimpleContainerData(DATA_COUNT));
    }

    public TavernSignMenu(int containerId, Inventory playerInventory, TavernSignBlockEntity sign, ContainerData data) {
        this(containerId, playerInventory, sign.getBlockPos(), data);
    }

    private TavernSignMenu(int containerId, Inventory playerInventory, BlockPos signPos, ContainerData data) {
        super(ModMenus.TAVERN_SIGN_MENU.get(), containerId);
        checkContainerDataCount(data, DATA_COUNT);
        this.signPos = signPos;
        this.data = data;
        this.access = ContainerLevelAccess.create(playerInventory.player.level(), signPos);
        addDataSlots(data);
    }

    public BlockPos getSignPos() {
        return signPos;
    }

    public boolean isOpen() {
        return data.get(0) != 0;
    }

    public int getRatingScaled() {
        return data.get(1);
    }

    public float getRating() {
        return data.get(1) / 100.0F;
    }

    public int getTreasury() {
        return data.get(2);
    }

    public int getServedCount() {
        return data.get(3);
    }

    public int getMissedCount() {
        return data.get(4);
    }

    public int getUpgrades() {
        return data.get(5);
    }

    public int getComboStreak() {
        return data.get(6);
    }

    public float getComboMultiplier() {
        int streak = getComboStreak();
        if (streak <= 1) {
            return 1.0F;
        }
        return Math.min(2.0F, 1.0F + (streak - 1) * 0.1F);
    }

    public TavernEventType getActiveEvent() {
        return TavernEventType.byId(data.get(7));
    }

    public int getEventTicksRemaining() {
        return Math.max(0, data.get(8));
    }

    public boolean hasUpgrade(int upgradeBit) {
        return (getUpgrades() & upgradeBit) != 0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.TAVERN_SIGN.get());
    }
}
