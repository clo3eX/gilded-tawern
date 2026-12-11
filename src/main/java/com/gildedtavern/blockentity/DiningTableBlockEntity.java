package com.gildedtavern.blockentity;

import com.gildedtavern.registry.ModBlockEntities;
import com.gildedtavern.registry.ModItems;
import com.gildedtavern.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class DiningTableBlockEntity extends BlockEntity {
    public static final int MAX_DIRTY_PLATES = 8;

    @Nullable
    private UUID seatedPatronUuid;
    private ItemStack tableMeal = ItemStack.EMPTY;
    private int dirtyPlates = 0;
    private int tipCoins = 0;
    private int staleCheckCooldown = 0;

    public DiningTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DINING_TABLE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, DiningTableBlockEntity be) {
        if (!(level instanceof ServerLevel sl) || be.seatedPatronUuid == null) {
            return;
        }
        if (be.staleCheckCooldown <= 0) {
            be.staleCheckCooldown = 40;
            Entity entity = sl.getEntity(be.seatedPatronUuid);
            boolean active = entity != null && entity.isAlive()
                    && (!(entity instanceof TavernOrderTarget target) || target.isPatronActiveState());
            if (!active) {
                be.seatedPatronUuid = null;
                be.sync();
            }
        } else {
            be.staleCheckCooldown--;
        }
    }

    public Optional<BlockPos> findSeatPosition() {
        if (level == null) {
            return Optional.empty();
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos sameY = worldPosition.relative(dir);
            if (isValidSeat(sameY)) {
                return Optional.of(sameY);
            }
            BlockPos belowY = sameY.below();
            if (isValidSeat(belowY)) {
                return Optional.of(belowY);
            }
        }
        return Optional.empty();
    }

    private boolean isValidSeat(BlockPos seatPos) {
        if (level == null || !level.isLoaded(seatPos)) {
            return false;
        }
        BlockState seatState = level.getBlockState(seatPos);
        if (!seatState.is(ModTags.Blocks.CHAIRS)) {
            return false;
        }
        BlockPos above = seatPos.above();
        return level.getBlockState(above).getCollisionShape(level, above).isEmpty();
    }

    public boolean isAvailableForPatron() {
        return seatedPatronUuid == null && dirtyPlates < MAX_DIRTY_PLATES && findSeatPosition().isPresent();
    }

    @Nullable
    public UUID getSeatedPatronUuid() {
        return seatedPatronUuid;
    }

    public void setSeatedPatronUuid(@Nullable UUID seatedPatronUuid) {
        this.seatedPatronUuid = seatedPatronUuid;
        sync();
    }

    public ItemStack getTableMeal() {
        return tableMeal;
    }

    public void setTableMeal(ItemStack tableMeal) {
        this.tableMeal = tableMeal.isEmpty() ? ItemStack.EMPTY : tableMeal.copyWithCount(1);
        sync();
    }

    public int getDirtyPlates() {
        return dirtyPlates;
    }

    public void setDirtyPlates(int dirtyPlates) {
        this.dirtyPlates = Math.clamp(dirtyPlates, 0, MAX_DIRTY_PLATES);
        sync();
    }

    public void addDirtyPlate() {
        if (dirtyPlates < MAX_DIRTY_PLATES) {
            dirtyPlates++;
            sync();
        }
    }

    public int getTipCoins() {
        return tipCoins;
    }

    public void setTipCoins(int tipCoins) {
        this.tipCoins = Math.max(0, tipCoins);
        sync();
    }

    public void addTipCoins(int coins) {
        if (coins > 0) {
            tipCoins += coins;
            sync();
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        if (!tableMeal.isEmpty()) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), tableMeal);
            tableMeal = ItemStack.EMPTY;
        }
        int remainingCoins = tipCoins;
        while (remainingCoins > 0) {
            int count = Math.min(64, remainingCoins);
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                    new ItemStack(ModItems.TAVERN_COIN.get(), count));
            remainingCoins -= count;
        }
        tipCoins = 0;

        int remainingPlates = dirtyPlates;
        while (remainingPlates > 0) {
            int count = Math.min(16, remainingPlates);
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(),
                    new ItemStack(ModItems.DIRTY_PLATE.get(), count));
            remainingPlates -= count;
        }
        dirtyPlates = 0;
    }

    public void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (seatedPatronUuid != null) {
            tag.putUUID("SeatedPatron", seatedPatronUuid);
        }
        if (!tableMeal.isEmpty()) {
            tag.put("TableMeal", tableMeal.save(registries));
        }
        tag.putInt("DirtyPlates", dirtyPlates);
        tag.putInt("TipCoins", tipCoins);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        seatedPatronUuid = tag.hasUUID("SeatedPatron") ? tag.getUUID("SeatedPatron") : null;
        tableMeal = tag.contains("TableMeal") ? ItemStack.parseOptional(registries, tag.getCompound("TableMeal")) : ItemStack.EMPTY;
        dirtyPlates = Math.clamp(tag.getInt("DirtyPlates"), 0, MAX_DIRTY_PLATES);
        tipCoins = Math.max(0, tag.getInt("TipCoins"));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
