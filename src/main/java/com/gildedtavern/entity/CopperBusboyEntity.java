package com.gildedtavern.entity;

import com.gildedtavern.blockentity.DiningTableBlockEntity;
import com.gildedtavern.blockentity.DishWasherBlockEntity;
import com.gildedtavern.blockentity.TavernSignBlockEntity;
import com.gildedtavern.entity.ai.BusboyCleanupGoal;
import dev.elifian.chaoslib.common.animatable.cache.AnimatableInstanceCache;
import dev.elifian.chaoslib.common.api.animatable.GeoLivingEntity;
import dev.elifian.chaoslib.common.api.animation.AnimatableManager;
import dev.elifian.chaoslib.common.api.animation.AnimationCondition;
import dev.elifian.chaoslib.common.api.animation.AnimationController;
import dev.elifian.chaoslib.common.api.animation.AnimationGraph;
import dev.elifian.chaoslib.common.api.animation.AnimationGraphState;
import dev.elifian.chaoslib.common.api.animation.PlayState;
import dev.elifian.chaoslib.common.api.animation.RawAnimation;
import dev.elifian.chaoslib.common.util.ChaosLibUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class CopperBusboyEntity extends PathfinderMob implements GeoLivingEntity {
    public static final int BOOST_DURATION_TICKS = 3600;
    public static final int MAX_CARRY_PLATES = 8;

    private static final EntityDataAccessor<Integer> DATA_CARRIED_PLATES =
            SynchedEntityData.defineId(CopperBusboyEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_BOOST_TICKS =
            SynchedEntityData.defineId(CopperBusboyEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PICKUP_TICKS =
            SynchedEntityData.defineId(CopperBusboyEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.copper_busboy.idle");
    private static final RawAnimation RUN_ANIM = RawAnimation.begin().thenLoop("animation.copper_busboy.run");
    private static final RawAnimation PICKUP_ANIM = RawAnimation.begin().thenPlay("animation.copper_busboy.pickup");
    private static final RawAnimation BOOSTED_ANIM = RawAnimation.begin().thenLoop("animation.copper_busboy.boosted");

    private enum AnimState implements AnimationGraphState<CopperBusboyEntity> {
        IDLE(e -> e.isBoosted() ? BOOSTED_ANIM : IDLE_ANIM),
        MOVE(e -> e.isBoosted() ? BOOSTED_ANIM : RUN_ANIM);

        private final java.util.function.Function<CopperBusboyEntity, RawAnimation> supplier;

        AnimState(java.util.function.Function<CopperBusboyEntity, RawAnimation> supplier) {
            this.supplier = supplier;
        }

        @Override
        public RawAnimation animation(CopperBusboyEntity animatable) {
            return supplier.apply(animatable);
        }
    }

    private static final AnimationGraph<CopperBusboyEntity, AnimState> ANIM_GRAPH =
            AnimationGraph.<CopperBusboyEntity, AnimState>builder(AnimState.IDLE)
                    .state(AnimState.MOVE)
                    .transition(AnimState.IDLE, AnimState.MOVE, AnimationCondition.MOVING, 3)
                    .transition(AnimState.MOVE, AnimState.IDLE, AnimationCondition.IDLE, 4)
                    .build();

    private final AnimatableInstanceCache animCache = ChaosLibUtil.createInstanceCache(this);

    @Nullable
    private BlockPos homeSignPos;

    public CopperBusboyEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_CARRIED_PLATES, 0);
        entityData.define(DATA_BOOST_TICKS, 0);
        entityData.define(DATA_PICKUP_TICKS, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BusboyCleanupGoal(this));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 6.0F));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, ANIM_GRAPH,
                (state, graphState) -> state.getAnimatable().isBoosted() ? 1.6D : 1.0D));
        controllers.add(new AnimationController<>(this, 0,
                state -> state.getAnimatable().isPickingUp() ? state.setAndContinue(PICKUP_ANIM) : PlayState.STOP)
                .priority(10));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide) {
            int boost = getBoostTicks();
            if (boost > 0) {
                setBoostTicks(boost - 1);
                if (level() instanceof ServerLevel sl && tickCount % 10 == 0) {
                    sl.sendParticles(ParticleTypes.WAX_ON,
                            getX(), getY() + 0.9D, getZ(), 2, 0.2D, 0.2D, 0.2D, 0.01D);
                }
            }
            int pickup = getPickupTicks();
            if (pickup > 0) {
                setPickupTicks(pickup - 1);
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.is(Items.GOLD_NUGGET) || held.is(Items.HONEY_BOTTLE)) {
            if (!level().isClientSide) {
                setBoostTicks(BOOST_DURATION_TICKS);
                if (!player.getAbilities().instabuild) {
                    boolean honey = held.is(Items.HONEY_BOTTLE);
                    held.shrink(1);
                    if (honey) {
                        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
                        if (!player.getInventory().add(bottle)) {
                            player.drop(bottle, false);
                        }
                    }
                }
                if (level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            getX(), getY() + 0.9D, getZ(), 10, 0.3D, 0.3D, 0.3D, 0.05D);
                }
                level().playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.8F, 1.3F);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    public boolean tryCollectFromTable(DiningTableBlockEntity table) {
        int space = MAX_CARRY_PLATES - getCarriedPlates();
        if (space <= 0 || table.getDirtyPlates() <= 0) {
            return false;
        }
        int taken = Math.min(space, table.getDirtyPlates());
        table.setDirtyPlates(table.getDirtyPlates() - taken);
        setCarriedPlates(getCarriedPlates() + taken);
        setPickupTicks(14);
        level().playSound(null, blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.6F, 1.2F);
        return true;
    }

    public boolean tryDepositToWasher(DishWasherBlockEntity washer) {
        int carried = getCarriedPlates();
        if (carried <= 0) {
            return false;
        }
        int space = DishWasherBlockEntity.MAX_PLATES - washer.getDirtyPlates();
        if (space <= 0) {
            return false;
        }
        int deposited = Math.min(carried, space);
        washer.setDirtyPlates(washer.getDirtyPlates() + deposited);
        setCarriedPlates(carried - deposited);
        setPickupTicks(14);
        level().playSound(null, blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.7F, 0.9F);
        return true;
    }

    public double getActiveMoveSpeed() {
        return isBoosted() ? 1.55D : 1.05D;
    }

    public int getCarriedPlates() {
        return entityData.get(DATA_CARRIED_PLATES);
    }

    public void setCarriedPlates(int plates) {
        entityData.set(DATA_CARRIED_PLATES, Mth.clamp(plates, 0, MAX_CARRY_PLATES));
    }

    public int getBoostTicks() {
        return entityData.get(DATA_BOOST_TICKS);
    }

    public void setBoostTicks(int ticks) {
        entityData.set(DATA_BOOST_TICKS, Math.max(0, ticks));
    }

    public boolean isBoosted() {
        return getBoostTicks() > 0;
    }

    public int getPickupTicks() {
        return entityData.get(DATA_PICKUP_TICKS);
    }

    public void setPickupTicks(int ticks) {
        entityData.set(DATA_PICKUP_TICKS, Math.max(0, ticks));
    }

    public boolean isPickingUp() {
        return getPickupTicks() > 0;
    }

    @Nullable
    public BlockPos getHomeSignPos() {
        return homeSignPos;
    }

    public void setHomeSignPos(@Nullable BlockPos homeSignPos) {
        this.homeSignPos = homeSignPos == null ? null : homeSignPos.immutable();
    }

    @Nullable
    public TavernSignBlockEntity resolveHomeSign(ServerLevel level) {
        if (homeSignPos != null && level.isLoaded(homeSignPos)
                && level.getBlockEntity(homeSignPos) instanceof TavernSignBlockEntity sign) {
            return sign;
        }
        return TavernSignBlockEntity.findNearestOpenSign(level, blockPosition(), 24).orElse(null);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("CarriedPlates", getCarriedPlates());
        tag.putInt("BoostTicks", getBoostTicks());
        tag.putInt("PickupTicks", getPickupTicks());
        if (homeSignPos != null) {
            tag.put("HomeSignPos", NbtUtils.writeBlockPos(homeSignPos));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setCarriedPlates(tag.getInt("CarriedPlates"));
        setBoostTicks(tag.getInt("BoostTicks"));
        setPickupTicks(tag.getInt("PickupTicks"));
        homeSignPos = tag.contains("HomeSignPos") ? NbtUtils.readBlockPos(tag.getCompound("HomeSignPos")) : null;
    }
}
