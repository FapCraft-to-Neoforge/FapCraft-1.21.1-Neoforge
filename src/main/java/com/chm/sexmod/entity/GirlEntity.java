package com.chm.sexmod.entity;

import com.chm.sexmod.AnimationIndex;
import com.chm.sexmod.GirlActions;
import com.chm.sexmod.GirlType;
import com.chm.sexmod.inventory.GirlInventoryMenu;
import com.chm.sexmod.item.AlliesLampItem;
import com.chm.sexmod.network.ModPayloads;
import com.chm.sexmod.registry.ModPotions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class GirlEntity extends PathfinderMob implements GeoEntity, MenuProvider {
    private static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> ANIMATION_SEQ = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> STAGE_LOOP = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DRESSED = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> HORNY = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> FAST_MODE = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> THRUSTING = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SHOW_METER = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> HORNY_FREE = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> SKIN_ID = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Boolean> FOLLOWING = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<BlockPos>> HOME_POS = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Boolean> GOING_HOME = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> GUARDING = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ARMOR_HIDE_MASK = SynchedEntityData.defineId(GirlEntity.class, EntityDataSerializers.INT);
    private static final double MAX_ACTION_DISTANCE_SQ = 64.0;
    public static Consumer<GirlEntity> openMenu = girl -> {};
    public static BiConsumer<GirlEntity, String> playCue = (girl, cue) -> {};

    private final GirlType girlType;
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private final SimpleContainer companionInventory = new SimpleContainer(GirlInventoryMenu.GIRL_TOTAL_SLOTS);
    private boolean syncingInventory;
    private GirlActions.@Nullable Action scene;
    private int stage;
    private int stageTicks;
    private int thrustTicks;
    private boolean stripping;
    private boolean stripTargetDressed;
    private boolean stripSwitched;
    private float sceneYaw;
    private int observedSeq = -1;
    private String observedClip = "";
    private boolean proxyMoving;
    private boolean proxyMode;
    private float proxyPitch;
    private float proxyNetYaw;
    private boolean proxySwinging;
    private boolean proxyCrouching;
    private boolean proxySprinting;
    private boolean proxyUsingBow;
    private boolean proxyUsingCrossbow;
    private boolean proxyBlocking;
    private boolean proxySwimming;
    private boolean wasSwingingAnim;
    private int swingVariant;

    public GirlEntity(EntityType<? extends GirlEntity> entityType, Level level, GirlType girlType) {
        super(entityType, level);
        this.girlType = girlType;
        this.companionInventory.addListener(container -> {
            if (!this.syncingInventory && !this.level().isClientSide()) {
                this.syncingInventory = true;
                super.setItemSlot(EquipmentSlot.HEAD, container.getItem(0));
                super.setItemSlot(EquipmentSlot.CHEST, container.getItem(1));
                super.setItemSlot(EquipmentSlot.LEGS, container.getItem(2));
                super.setItemSlot(EquipmentSlot.FEET, container.getItem(3));
                super.setItemSlot(EquipmentSlot.MAINHAND, container.getItem(GirlInventoryMenu.MAINHAND_SLOT));
                super.setItemSlot(EquipmentSlot.OFFHAND, container.getItem(GirlInventoryMenu.OFFHAND_SLOT));
                this.syncingInventory = false;
            }
        });
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    public GirlType girlType() {
        return this.girlType;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, true) {
            @Override
            public boolean canUse() {
                return !GirlEntity.this.inScene() && !GirlEntity.this.isGoingHome() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !GirlEntity.this.inScene() && !GirlEntity.this.isGoingHome() && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(2, new FollowOwnerGoal(this));
        this.goalSelector.addGoal(3, new GoHomeGoal(this));
        this.goalSelector.addGoal(4, new HomeBoundWanderGoal(this, 0.7D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F) {
            @Override
            public boolean canUse() {
                return !GirlEntity.this.inScene() && !GirlEntity.this.isGoingHome() && super.canUse();
            }
        });
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this) {
            @Override
            public boolean canUse() {
                return !GirlEntity.this.inScene() && !GirlEntity.this.isGoingHome() && super.canUse();
            }
        });

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                if (GirlEntity.this.inScene() || !GirlEntity.this.isGuarding() || !super.canUse()) {
                    return false;
                }
                LivingEntity attacker = GirlEntity.this.getLastHurtByMob();
                return attacker == null || GirlEntity.this.getOwnerUUID().map(u -> !u.equals(attacker.getUUID())).orElse(true);
            }
        });
        this.targetSelector.addGoal(2, new ProtectOwnerGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ANIMATION, "");
        builder.define(ANIMATION_SEQ, 0);
        builder.define(STAGE_LOOP, false);
        builder.define(DRESSED, true);
        builder.define(HORNY, 0.0F);
        builder.define(FAST_MODE, false);
        builder.define(THRUSTING, false);
        builder.define(SHOW_METER, false);
        builder.define(HORNY_FREE, false);
        builder.define(SKIN_ID, "");
        builder.define(OWNER_UUID, Optional.empty());
        builder.define(FOLLOWING, false);
        builder.define(HOME_POS, Optional.empty());
        builder.define(GOING_HOME, false);
        builder.define(GUARDING, true);
        builder.define(ARMOR_HIDE_MASK, 0);
    }

    public static int armorBit(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> 1;
            case CHEST -> 2;
            case LEGS -> 4;
            case FEET -> 8;
            default -> 0;
        };
    }

    public int getArmorHideMask() {
        return this.entityData.get(ARMOR_HIDE_MASK);
    }

    public void setArmorHideMask(int mask) {
        this.entityData.set(ARMOR_HIDE_MASK, mask & 0xF);
    }

    public boolean isArmorSlotHidden(EquipmentSlot slot) {
        int bit = armorBit(slot);
        return bit != 0 && (this.getArmorHideMask() & bit) != 0;
    }

    public void toggleArmorSlotHidden(EquipmentSlot slot) {
        int bit = armorBit(slot);
        if (bit != 0) {
            this.setArmorHideMask(this.getArmorHideMask() ^ bit);
        }
    }

    public String getAnimation() {
        return this.entityData.get(ANIMATION);
    }

    public int getAnimationSeq() {
        return this.entityData.get(ANIMATION_SEQ);
    }

    public boolean isDressed() {
        return !this.girlType.hasOutfit() || this.entityData.get(DRESSED);
    }

    public void setDressed(boolean dressed) {
        this.entityData.set(DRESSED, dressed);
    }

    public float getHorny() {
        return this.entityData.get(HORNY);
    }

    public void setHorny(float value) {
        this.entityData.set(HORNY, Math.max(0.0F, Math.min(100.0F, value)));
    }

    public boolean isFastMode() {
        return this.entityData.get(FAST_MODE);
    }

    public void setFastMode(boolean fast) {
        this.entityData.set(FAST_MODE, fast);
    }

    public boolean isThrusting() {
        return this.entityData.get(THRUSTING);
    }

    private void setThrusting(boolean thrusting) {
        this.entityData.set(THRUSTING, thrusting);
    }

    public boolean showsHornyMeter() {
        return this.entityData.get(SHOW_METER);
    }

    public boolean isHornyFree() {
        return this.entityData.get(HORNY_FREE);
    }

    public String getSkinId() {
        return this.entityData.get(SKIN_ID);
    }

    public void setSkinId(String skinId) {
        String normalized = skinId == null ? "" : skinId;
        String prev = this.entityData.get(SKIN_ID);
        this.entityData.set(SKIN_ID, normalized);
        if (!normalized.equals(prev)) {
            this.resetAnimationCache();
        }
    }

    public void resetAnimationCache() {
        var manager = this.geoCache.getManagerForId(this.getId());
        if (manager != null) {
            for (var controller : manager.getAnimationControllers().values()) {
                controller.forceAnimationReset();
            }
        }
    }

    public SimpleContainer getCompanionInventory() {
        return this.companionInventory;
    }

    public Optional<UUID> getOwnerUUID() {
        return this.entityData.get(OWNER_UUID);
    }

    public void setOwnerUUID(@Nullable UUID owner) {
        this.entityData.set(OWNER_UUID, Optional.ofNullable(owner));
    }

    public boolean isFollowing() {
        return this.entityData.get(FOLLOWING);
    }

    public void setFollowing(boolean following) {
        this.entityData.set(FOLLOWING, following);
        if (following) {
            this.setGoingHome(false);
        }
    }

    public Optional<BlockPos> getHomePos() {
        return this.entityData.get(HOME_POS);
    }

    public void setHomePos(@Nullable BlockPos pos) {
        this.entityData.set(HOME_POS, Optional.ofNullable(pos));
    }

    public boolean isGoingHome() {
        return this.entityData.get(GOING_HOME);
    }

    public void setGoingHome(boolean goingHome) {
        this.entityData.set(GOING_HOME, goingHome);
        if (goingHome) {
            this.entityData.set(FOLLOWING, false);
        }
    }

    public boolean isGuarding() {
        return this.entityData.get(GUARDING);
    }

    public void setGuarding(boolean guarding) {
        this.entityData.set(GUARDING, guarding);
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        super.setItemSlot(slot, stack);
        if (!this.syncingInventory) {
            int idx = switch (slot) {
                case HEAD -> 0;
                case CHEST -> 1;
                case LEGS -> 2;
                case FEET -> 3;
                case MAINHAND -> GirlInventoryMenu.MAINHAND_SLOT;
                case OFFHAND -> GirlInventoryMenu.OFFHAND_SLOT;
                default -> -1;
            };
            if (idx >= 0) {
                this.syncingInventory = true;
                this.companionInventory.setItem(idx, stack);
                this.syncingInventory = false;
            }
        }
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new GirlInventoryMenu(containerId, playerInventory, this);
    }

    public void handleCompanionCommand(ServerPlayer player, int cmdId) {
        if (player.distanceToSqr(this) > MAX_ACTION_DISTANCE_SQ) {
            this.sayTo(player, "Подойди поближе~");
            return;
        }
        if (this.inScene()) {
            this.sayTo(player, "Я сейчас занята~");
            return;
        }
        this.setOwnerUUID(player.getUUID());
        this.setPersistenceRequired();
        switch (cmdId) {
            case ModPayloads.CMD_OPEN_INVENTORY ->
                    player.openMenu(this, buf -> buf.writeVarInt(this.getId()));
            case ModPayloads.CMD_TOGGLE_FOLLOW -> {
                boolean next = !this.isFollowing();
                this.setFollowing(next);
                this.sayTo(player, next ? "Иду за тобой~" : "Хорошо, постою здесь.");
            }
            case ModPayloads.CMD_SET_HOME -> {
                BlockPos pos = this.blockPosition();
                this.setHomePos(pos);
                this.setGoingHome(false);
                this.sayTo(player, "Запомнила дом: " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ());
            }
            case ModPayloads.CMD_GO_HOME -> {
                if (this.getHomePos().isEmpty()) {
                    this.sayTo(player, "Сначала укажи точку дома!");
                } else {
                    this.setGoingHome(true);
                    this.sayTo(player, "Возвращаюсь домой~");
                }
            }
            case ModPayloads.CMD_TOGGLE_GUARD -> {
                boolean next = !this.isGuarding();
                this.setGuarding(next);
                if (!next) {
                    this.setTarget(null);
                }
                this.sayTo(player, next ? "Буду защищать тебя!" : "Больше не лезу в драку.");
            }
            case ModPayloads.CMD_TOGGLE_ARMOR_HEAD -> this.toggleArmorSlotHidden(EquipmentSlot.HEAD);
            case ModPayloads.CMD_TOGGLE_ARMOR_CHEST -> this.toggleArmorSlotHidden(EquipmentSlot.CHEST);
            case ModPayloads.CMD_TOGGLE_ARMOR_LEGS -> this.toggleArmorSlotHidden(EquipmentSlot.LEGS);
            case ModPayloads.CMD_TOGGLE_ARMOR_FEET -> this.toggleArmorSlotHidden(EquipmentSlot.FEET);
            default -> {}
        }
    }

    public boolean inScene() {
        return !this.getAnimation().isEmpty();
    }

    public void setProxyMoving(boolean moving) {
        this.proxyMoving = moving;
    }

    public void setProxyPose(boolean moving, float pitch, float netYaw, boolean swinging, boolean crouching) {
        this.setProxyPose(moving, pitch, netYaw, swinging, crouching, false, false, false, false, false);
    }

    public void setProxyPose(
            boolean moving,
            float pitch,
            float netYaw,
            boolean swinging,
            boolean crouching,
            boolean sprinting,
            boolean usingBow,
            boolean usingCrossbow,
            boolean blocking,
            boolean swimming
    ) {
        this.proxyMode = true;
        this.proxyMoving = moving;
        this.proxyPitch = pitch;
        this.proxyNetYaw = netYaw;
        this.proxySwinging = swinging;
        this.proxyCrouching = crouching;
        this.proxySprinting = sprinting;
        this.proxyUsingBow = usingBow;
        this.proxyUsingCrossbow = usingCrossbow;
        this.proxyBlocking = blocking;
        this.proxySwimming = swimming;
    }

    public boolean isProxyMode() {
        return this.proxyMode;
    }

    public float getProxyPitch() {
        return this.proxyPitch;
    }

    public float getProxyNetYaw() {
        return this.proxyNetYaw;
    }

    public boolean isProxyCrouching() {
        return this.proxyCrouching;
    }

    public void startSummonScene(String clipName, ServerPlayer summoner) {
        AnimationIndex index = AnimationIndex.get(this.girlType);
        String resolved = index.has(clipName) ? clipName : (index.has("summon") ? "summon" : null);
        if (resolved == null) {
            this.sayTo(summoner, "Загадывай желание~");
            return;
        }
        this.scene = new GirlActions.Action("summon", null, 0, false, false, true, List.of(resolved));
        this.stage = 0;
        this.stripping = false;
        this.stripSwitched = true;
        this.setHorny(0.0F);
        this.setFastMode(false);
        this.entityData.set(SHOW_METER, false);
        this.lockRotation();
        this.setAnimation(resolved);
    }

    private void setAnimation(String clip) {
        boolean loop = !clip.isEmpty()
                && this.scene != null
                && !this.stripping
                && !isCumClip(clip)
                && this.scene.partner()
                && this.stage >= findSlowStageIndex(this.scene.stages())
                && (hasLoopStage(this.scene) || !clip.isEmpty());
        this.entityData.set(STAGE_LOOP, loop);
        this.entityData.set(ANIMATION, clip);
        this.entityData.set(ANIMATION_SEQ, this.getAnimationSeq() + 1);
        this.stageTicks = 0;
    }

    private void sayTo(ServerPlayer player, String russianLine) {
        ModPayloads.sendNpcLine(player, this.girlType.russianName, russianLine);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || player.isShiftKeyDown() || player.isSpectator()) {
            return super.mobInteract(player, hand);
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof ThrowablePotionItem || held.getItem() instanceof AlliesLampItem) {
            return InteractionResult.PASS;
        }
        if (this.level().isClientSide() && !this.inScene()) {
            openMenu.accept(this);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide());
    }

    public void performAction(ServerPlayer player, String actionId) {
        if (player.distanceToSqr(this) > MAX_ACTION_DISTANCE_SQ) {
            this.sayTo(player, "Подойди поближе~");
            return;
        }
        if (this.inScene()) {
            this.sayTo(player, "Я сейчас занята~");
            return;
        }
        AnimationIndex index = AnimationIndex.get(this.girlType);
        if (GirlActions.DRESS.equals(actionId)) {
            if (!this.girlType.hasOutfit() || this.isDressed()) {
                return;
            }
            String dressClip = index.has("dress") ? "dress" : (index.has("strip") ? "strip" : null);
            this.sayTo(player, "Ладно, одеваюсь~");
            if (dressClip != null) {
                this.startOutfitTransition(GirlActions.DRESS, dressClip, true);
            } else {
                this.setDressed(true);
            }
            return;
        }
        if (GirlActions.STRIP.equals(actionId)) {
            if (!this.girlType.hasOutfit() || !this.isDressed()) {
                this.sayTo(player, "Другой одежды нет.");
                return;
            }
            if (this.girlType == GirlType.JENNY && !this.charge(player, new ItemStack(Items.GOLD_INGOT), 1)) {
                return;
            }
            String stripClip = index.has("undress") ? "undress" : (index.has("strip") ? "strip" : null);
            this.sayTo(player, "Смотри внимательно~");
            if (stripClip != null) {
                this.startOutfitTransition(GirlActions.STRIP, stripClip, false);
            } else {
                this.setDressed(false);
            }
            return;
        }

        GirlActions.Action action = GirlActions.find(this.girlType, actionId);
        if (action == null) {
            return;
        }
        if (action.partner() && (player.isPassenger() || this.isVehicle())) {
            this.sayTo(player, "Я сейчас занята~");
            return;
        }
        if (action.cost() != null && !this.charge(player, new ItemStack(action.cost()), action.count())) {
            return;
        }
        this.scene = action;
        this.setHorny(0.0F);
        this.setFastMode(false);
        this.entityData.set(SHOW_METER, action.partner() && hasLoopStage(action));
        this.lockRotation();
        if (action.partner()) {
            player.startRiding(this);
            this.sayTo(player, "Пробел — темп, I — скорость, Shift — выйти.");
        } else if ("rich".equals(action.id()) && this.girlType == GirlType.ALLIE) {
            this.grantRichWish(player);
        }
        if (action.stripFirst() && this.girlType.hasOutfit() && this.isDressed() && index.has("strip")) {
            this.stage = -1;
            this.stripping = true;
            this.stripTargetDressed = false;
            this.stripSwitched = false;
            this.setAnimation("strip");
        } else {
            this.stage = 0;
            this.stripping = false;
            this.stripSwitched = true;
            this.setAnimation(action.stages().getFirst());
        }
    }

    private void startOutfitTransition(String actionId, String clipName, boolean targetDressed) {
        this.scene = new GirlActions.Action(actionId, null, 0, false, false, true, List.of());
        this.stage = -1;
        this.stripping = true;
        this.stripTargetDressed = targetDressed;
        this.stripSwitched = false;
        this.setHorny(0.0F);
        this.setFastMode(false);
        this.entityData.set(SHOW_METER, false);
        this.lockRotation();
        this.setAnimation(clipName);
    }

    /** Клавиша I: пропускает интро либо переключает скорость (обычная <-> быстрая), а при 100% запускает финал. */
    public void toggleSpeedByPlayer(ServerPlayer player) {
        if (this.scene == null || this.stripping || player.distanceToSqr(this) > MAX_ACTION_DISTANCE_SQ) {
            return;
        }
        if (this.scene.partner() && !this.hasPassenger(player)) {
            return;
        }
        List<String> stages = this.scene.stages();
        if (this.stage < 0 || this.stage >= stages.size()) {
            return;
        }
        String current = stages.get(this.stage);
        if (isCumClip(current)) {
            return;
        }
        int cumIdx = findCumStageIndex(stages);
        int slowIdx = findSlowStageIndex(stages);

        if (this.stage < slowIdx) {
            this.stage = slowIdx;
            this.setFastMode(false);
            this.setAnimation(stages.get(this.stage));
            this.sayTo(player, "Начинаем~");
            return;
        }
        if (this.getHorny() >= 100.0F && cumIdx >= 0) {
            this.triggerCumStage(cumIdx);
            return;
        }
        int fastStart = findFastStageIndex(stages, slowIdx, cumIdx);
        int fastEnd = cumIdx >= 0 ? cumIdx - 1 : stages.size() - 1;
        if (fastStart >= 0 && fastStart <= fastEnd) {
            if (!this.isFastMode()) {
                this.setFastMode(true);
                this.stage = fastStart;
                this.setAnimation(stages.get(this.stage));
                this.sayTo(player, "Быстрее~!");
            } else if (this.stage < fastEnd) {
                this.stage++;
                this.setAnimation(stages.get(this.stage));
                this.sayTo(player, "Ещё быстрее~!");
            } else {
                this.setFastMode(false);
                this.stage = slowIdx;
                this.setAnimation(stages.get(this.stage));
                this.sayTo(player, "Помедленнее~");
            }
        } else {
            boolean nextFast = !this.isFastMode();
            this.setFastMode(nextFast);
            this.sayTo(player, nextFast ? "Быстрый темп~" : "Обычный темп~");
        }
    }

    /** Клавиша Пробел: ускоряет анимацию, наполняет шкалу возбуждения, а при 100% (новым нажатием) запускает финал. */
    public void thrustByPlayer(ServerPlayer player, boolean triggerFinish) {
        if (this.scene == null || this.stripping || player.distanceToSqr(this) > MAX_ACTION_DISTANCE_SQ) {
            return;
        }
        if (this.scene.partner() && !this.hasPassenger(player)) {
            return;
        }
        List<String> stages = this.scene.stages();
        if (this.stage < 0 || this.stage >= stages.size()) {
            return;
        }
        String current = stages.get(this.stage);
        if (isCumClip(current)) {
            return;
        }
        this.thrustTicks = 12;
        this.setThrusting(true);

        int cumIdx = findCumStageIndex(stages);
        int slowIdx = findSlowStageIndex(stages);
        if (this.stage < slowIdx) {
            this.setHorny(this.getHorny() + 2.5F);
            return;
        }
        if (this.getHorny() >= 100.0F && cumIdx >= 0) {
            if (triggerFinish) {
                this.triggerCumStage(cumIdx);
            }
            return;
        }
        float gain = this.isFastMode() ? 7.5F : 4.5F;
        float updated = Math.min(100.0F, this.getHorny() + gain);
        this.setHorny(updated);
        if (updated >= 100.0F && cumIdx >= 0) {
            this.sayTo(player, "Я почти... нажми Пробел!");
        }
    }

    private void triggerCumStage(int cumIdx) {
        if (this.scene == null) {
            return;
        }
        this.setFastMode(false);
        this.stage = cumIdx;
        this.setAnimation(this.scene.stages().get(cumIdx));
    }

    private void grantRichWish(ServerPlayer player) {
        ItemStack[] gifts = {
                new ItemStack(Items.EMERALD, 4),
                new ItemStack(Items.GOLD_INGOT, 3),
                new ItemStack(Items.DIAMOND, 1)
        };
        for (ItemStack gift : gifts) {
            if (!player.getInventory().add(gift)) {
                player.drop(gift, false);
            }
        }
        this.sayTo(player, "Исполнено! Получай сокровища~");
    }

    private boolean charge(ServerPlayer player, ItemStack price, int count) {
        if (player.isCreative() || count <= 0 || this.isHornyFree()) {
            return true;
        }
        int found = 0;
        var inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (ItemStack.isSameItem(stack, price)) {
                found += stack.getCount();
            }
        }
        if (found < count) {
            this.sayTo(player, "Мне нужно " + count + "× " + price.getHoverName().getString() + "!");
            return false;
        }
        int left = count;
        for (int slot = 0; slot < inventory.getContainerSize() && left > 0; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (ItemStack.isSameItem(stack, price)) {
                int take = Math.min(left, stack.getCount());
                stack.shrink(take);
                left -= take;
            }
        }
        inventory.setChanged();
        player.containerMenu.broadcastChanges();
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        boolean hasEffect = this.hasEffect(ModPotions.HORNY_EFFECT);
        if (hasEffect != this.isHornyFree()) {
            this.entityData.set(HORNY_FREE, hasEffect);
        }
        if (hasEffect && this.tickCount % 16 == 0 && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HEART,
                    this.getX(), this.getY() + this.getBbHeight() * 0.78D, this.getZ(),
                    1, 0.25D, 0.20D, 0.25D, 0.02D);
        }
        if (this.scene == null) {
            if (this.isVehicle()) {
                this.ejectPassengers();
            }
            if (this.inScene()) {
                this.setAnimation("");
            }
            return;
        }
        if (this.getFirstPassenger() instanceof ServerPlayer rider && rider.isShiftKeyDown()) {
            this.endScene();
            return;
        }
        if (this.scene.partner() && !this.stripping && !this.isVehicle() && this.stage >= 0) {
            this.endScene();
            return;
        }
        this.getNavigation().stop();
        this.setYRot(this.sceneYaw);
        this.setYBodyRot(this.sceneYaw);
        this.setYHeadRot(this.sceneYaw);
        if (this.thrustTicks > 0) {
            this.thrustTicks--;
            if (this.thrustTicks == 0) {
                this.setThrusting(false);
            }
        }
        this.stageTicks++;
        String currentClip = this.getAnimation();
        AnimationIndex.Clip clip = AnimationIndex.get(this.girlType).clip(currentClip);
        if (clip == null) {
            this.endScene();
            return;
        }
        if (this.stripping && !this.stripSwitched && clip.switchTicks() > 0 && this.stageTicks >= clip.switchTicks()) {
            this.setDressed(this.stripTargetDressed);
            this.stripSwitched = true;
        }
        if (this.stripping) {
            if (this.stageTicks >= Math.max(1, Math.round(clip.seconds() * 20.0F))) {
                if (this.scene.stages().isEmpty()) {
                    this.endScene();
                } else {
                    this.nextStage();
                }
            }
            return;
        }

        List<String> stages = this.scene.stages();
        if (this.stage < 0 || this.stage >= stages.size()) {
            this.endScene();
            return;
        }
        if (isCumClip(currentClip)) {
            int duration = Math.max(20, Math.round(clip.seconds() * 20.0F));
            if (this.stageTicks >= duration) {
                this.endScene();
            }
            return;
        }

        int slowIdx = findSlowStageIndex(stages);
        boolean isLoopStage = this.scene.partner() && this.stage >= slowIdx && hasLoopStage(this.scene);
        if (isLoopStage) {
            // Плавный пассивный рост шкалы + ускорение в быстром темпе и от нажатий Пробела
            float passive = this.isFastMode() ? 0.35F : 0.14F;
            if (this.getHorny() < 100.0F) {
                float next = Math.min(100.0F, this.getHorny() + passive);
                this.setHorny(next);
                if (next >= 100.0F && this.getFirstPassenger() instanceof ServerPlayer rider) {
                    this.sayTo(rider, "Шкала заполнена — нажми Пробел!");
                }
            }
            return;
        }

        // Одиночные/интро клипы переходят дальше по длительности
        int duration = Math.max(1, Math.round(clip.seconds() * 20.0F));
        if (this.stageTicks >= duration) {
            this.nextStage();
        }
    }

    private void nextStage() {
        if (this.scene == null) {
            return;
        }
        if (this.stripping) {
            this.stripping = false;
            if (!this.stripSwitched) {
                this.setDressed(this.stripTargetDressed);
                this.stripSwitched = true;
            }
        }
        this.stage++;
        if (this.stage >= this.scene.stages().size()) {
            this.endScene();
        } else {
            this.setAnimation(this.scene.stages().get(this.stage));
        }
    }

    private void endScene() {
        this.scene = null;
        this.stripping = false;
        this.stripSwitched = false;
        this.stage = 0;
        this.thrustTicks = 0;
        this.setHorny(0.0F);
        this.setFastMode(false);
        this.setThrusting(false);
        this.entityData.set(SHOW_METER, false);
        this.ejectPassengers();
        this.setAnimation("");
    }

    private void lockRotation() {
        this.sceneYaw = this.getYRot();
        this.getNavigation().stop();
    }

    private static boolean hasLoopStage(GirlActions.Action action) {
        if (action.stages().size() > 1) {
            return true;
        }
        if (action.stages().isEmpty()) {
            return false;
        }
        String only = action.stages().getFirst().toLowerCase(Locale.ROOT);
        return only.contains("slow") || only.contains("fast") || only.contains("suck") || only.contains("thrust") || only.contains("lick");
    }

    private static boolean isIntroName(String name) {
        String low = name.toLowerCase(Locale.ROOT);
        return low.contains("intro") || low.contains("start") || low.contains("prepare") || low.contains("insert");
    }

    private static boolean isCumClip(String name) {
        return name.toLowerCase(Locale.ROOT).contains("cum");
    }

    private static int findCumStageIndex(List<String> stages) {
        for (int i = stages.size() - 1; i >= 0; i--) {
            if (isCumClip(stages.get(i))) {
                return i;
            }
        }
        return -1;
    }

    private static int findSlowStageIndex(List<String> stages) {
        for (int i = 0; i < stages.size(); i++) {
            String s = stages.get(i);
            if (!isIntroName(s) && !isCumClip(s)) {
                return i;
            }
        }
        return 0;
    }

    private static int findFastStageIndex(List<String> stages, int slowIdx, int cumIdx) {
        int limit = cumIdx >= 0 ? cumIdx : stages.size();
        for (int i = slowIdx + 1; i < limit; i++) {
            String low = stages.get(i).toLowerCase(Locale.ROOT);
            if (low.contains("fast") || low.contains("hard") || low.contains("thrust")) {
                return i;
            }
        }
        return slowIdx + 1 < limit ? slowIdx + 1 : -1;
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || this.inScene();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof Player && this.getPassengers().isEmpty();
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction moveFunction) {
        moveFunction.accept(passenger, this.getX(), this.getY(), this.getZ());
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!this.level().isClientSide() && this.scene != null && this.scene.partner()) {
            this.endScene();
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide() && this.scene != null) {
            this.endScene();
        }
        super.remove(reason);
    }

    @Override
    public boolean isPushable() {
        return !this.inScene() && super.isPushable();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean damaged = super.hurt(source, amount);
        if (damaged && !this.level().isClientSide()) {
            if (this.scene != null) {
                this.endScene();
            }
            if (source.getEntity() instanceof ServerPlayer attacker) {
                this.sayTo(attacker, this.getHealth() <= 6.0F ? "Хватит, больно же!" : "Ай! За что?!");
            }
        }
        return damaged;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(this.inScene() ? 1.5 : 0.5);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        for (int i = 0; i < this.companionInventory.getContainerSize(); i++) {
            ItemStack stack = this.companionInventory.getItem(i);
            if (!stack.isEmpty()) {
                this.spawnAtLocation(stack);
                this.companionInventory.setItem(i, ItemStack.EMPTY);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Dressed", this.entityData.get(DRESSED));
        String skin = this.getSkinId();
        if (!skin.isEmpty()) {
            tag.putString("SkinId", skin);
        }
        this.getOwnerUUID().ifPresent(uuid -> tag.putUUID("OwnerUUID", uuid));
        tag.putBoolean("Following", this.isFollowing());
        tag.putBoolean("GoingHome", this.isGoingHome());
        tag.putBoolean("Guarding", this.isGuarding());
        tag.putInt("ArmorHideMask", this.getArmorHideMask());
        this.getHomePos().ifPresent(pos -> {
            tag.putInt("HomeX", pos.getX());
            tag.putInt("HomeY", pos.getY());
            tag.putInt("HomeZ", pos.getZ());
        });
        tag.put("GirlInventory", this.companionInventory.createTag(this.registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setDressed(tag.getBoolean("Dressed") || !tag.contains("Dressed"));
        if (tag.contains("SkinId")) {
            this.setSkinId(tag.getString("SkinId"));
        }
        if (tag.hasUUID("OwnerUUID")) {
            this.setOwnerUUID(tag.getUUID("OwnerUUID"));
        }
        this.setFollowing(tag.getBoolean("Following"));
        if (tag.contains("GoingHome")) {
            this.setGoingHome(tag.getBoolean("GoingHome"));
        }
        if (tag.contains("Guarding")) {
            this.setGuarding(tag.getBoolean("Guarding"));
        }
        if (tag.contains("ArmorHideMask")) {
            this.setArmorHideMask(tag.getInt("ArmorHideMask"));
        }
        if (tag.contains("HomeX") && tag.contains("HomeY") && tag.contains("HomeZ")) {
            this.setHomePos(new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ")));
        }
        if (tag.contains("GirlInventory", Tag.TAG_LIST)) {
            this.syncingInventory = true;
            this.companionInventory.fromTag(tag.getList("GirlInventory", Tag.TAG_COMPOUND), this.registryAccess());
            super.setItemSlot(EquipmentSlot.HEAD, this.companionInventory.getItem(0));
            super.setItemSlot(EquipmentSlot.CHEST, this.companionInventory.getItem(1));
            super.setItemSlot(EquipmentSlot.LEGS, this.companionInventory.getItem(2));
            super.setItemSlot(EquipmentSlot.FEET, this.companionInventory.getItem(3));
            super.setItemSlot(EquipmentSlot.MAINHAND, this.companionInventory.getItem(GirlInventoryMenu.MAINHAND_SLOT));
            super.setItemSlot(EquipmentSlot.OFFHAND, this.companionInventory.getItem(GirlInventoryMenu.OFFHAND_SLOT));
            this.syncingInventory = false;
        }
    }

    private String selectAttackClip(AnimationIndex index) {
        int slot = Math.floorMod(this.swingVariant, 3);
        String candidate = "attack" + slot;
        if (index.has(candidate)) {
            return candidate;
        }
        return index.has("attack0") ? "attack0" : (index.has("attack1") ? "attack1" : "attack2");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationIndex index = AnimationIndex.get(this.girlType);
        AnimationController<GirlEntity> controller = new AnimationController<>(this, "main", 3, state -> {
            String clipName = this.getAnimation();
            boolean forceLoop;
            boolean forceOnce = false;
            if (clipName.isEmpty()) {
                this.observedSeq = this.getAnimationSeq();
                this.observedClip = "";
                boolean moving = this.proxyMode
                        ? this.proxyMoving
                        : (state.isMoving() || this.getDeltaMovement().horizontalDistanceSqr() > 0.0004D);
                boolean crouching = this.proxyMode ? this.proxyCrouching : this.isCrouching();
                boolean sprinting = this.proxyMode ? this.proxySprinting : (this.isSprinting() || (this.getTarget() != null && moving));
                boolean usingCrossbow = this.proxyMode ? this.proxyUsingCrossbow : (this.isUsingItem() && this.getUseItem().is(Items.CROSSBOW));
                boolean usingBow = this.proxyMode ? this.proxyUsingBow : (this.isUsingItem() && this.getUseItem().is(Items.BOW));
                boolean blocking = this.proxyMode ? this.proxyBlocking : (this.isUsingItem() && this.getUseItem().is(Items.SHIELD));
                boolean swimming = this.proxyMode ? this.proxySwimming : (this.isSwimming() || this.isInWater());

                if (blocking && (index.has("shieldup") || index.has("shield"))) {
                    clipName = index.has("shieldup") ? "shieldup" : "shield";
                } else if (usingCrossbow && (index.has("crossbowcharge") || index.has("bowcharge"))) {
                    clipName = index.has("crossbowcharge") ? "crossbowcharge" : "bowcharge";
                } else if (usingBow && index.has("bowcharge")) {
                    clipName = "bowcharge";
                } else if (crouching && moving && index.has("crouch_walk")) {
                    clipName = "crouch_walk";
                } else if (crouching && moving && index.has("crouchwalk")) {
                    clipName = "crouchwalk";
                } else if (crouching && index.has("crouch_idle")) {
                    clipName = "crouch_idle";
                } else if (crouching && index.has("crouchidle")) {
                    clipName = "crouchidle";
                } else if (swimming && moving && index.has("swim")) {
                    clipName = "swim";
                } else if (moving && sprinting && index.has("run")) {
                    clipName = "run";
                } else if (moving && sprinting && index.has("fastwalk")) {
                    clipName = "fastwalk";
                } else if (moving && index.has("walk")) {
                    clipName = "walk";
                } else if (index.has("idle")) {
                    clipName = "idle";
                } else {
                    clipName = "null";
                }
                forceLoop = true;
            } else {
                int seq = this.getAnimationSeq();
                if (this.observedSeq != seq) {
                    boolean sameClipReplay = clipName.equals(this.observedClip);
                    this.observedSeq = seq;
                    this.observedClip = clipName;
                    // Сбрасываем контроллер только при явном повторе того же клипа;
                    // при переключении медленно <-> быстро GeckoLib плавно переходит сам.
                    if (sameClipReplay) {
                        state.getController().forceAnimationReset();
                    }
                }
                if (this.entityData.get(STAGE_LOOP) && !isCumClip(clipName)) {
                    forceLoop = true;
                } else if (isCumClip(clipName)
                        || "strip".equalsIgnoreCase(clipName)
                        || "dress".equalsIgnoreCase(clipName)
                        || "undress".equalsIgnoreCase(clipName)
                        || clipName.toLowerCase(Locale.ROOT).startsWith("summon")
                        || "rich".equalsIgnoreCase(clipName)) {
                    forceLoop = false;
                    forceOnce = true;
                } else if (isIntroName(clipName)) {
                    forceLoop = false;
                    forceOnce = true;
                } else {
                    forceLoop = true;
                }
            }
            AnimationIndex.Clip clip = index.clip(clipName);
            if (clip == null) {
                return PlayState.STOP;
            }
            boolean loop = !forceOnce && (forceLoop || clip.loops());
            return state.setAndContinue(clip.raw(loop));
        });
        controller.setSoundKeyframeHandler(event -> playCue.accept(this, event.getKeyframeData().getSound()));
        controllers.add(controller);

        AnimationController<GirlEntity> combatController = new AnimationController<>(this, "combat", 0, state -> {
            if (this.inScene()) {
                this.wasSwingingAnim = false;
                return PlayState.STOP;
            }
            boolean swinging = this.proxyMode ? this.proxySwinging : this.swinging;
            boolean freshSwing = swinging && !this.wasSwingingAnim;
            this.wasSwingingAnim = swinging;
            if (!swinging) {
                return PlayState.STOP;
            }
            if (freshSwing) {
                state.getController().forceAnimationReset();
            }
            String attackClip = index.has("attack0") ? "attack0" : this.selectAttackClip(index);
            AnimationIndex.Clip clip = index.clip(attackClip);
            if (clip == null) {
                return PlayState.STOP;
            }
            return state.setAndContinue(clip.raw(false));
        });
        combatController.setSoundKeyframeHandler(event -> playCue.accept(this, event.getKeyframeData().getSound()));
        controllers.add(combatController);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    private static boolean trySafeTeleportNear(GirlEntity girl, BlockPos center) {
        for (int i = 0; i < 10; i++) {
            int dx = girl.getRandom().nextInt(5) - 2;
            int dz = girl.getRandom().nextInt(5) - 2;
            int dy = girl.getRandom().nextInt(3) - 1;
            BlockPos pos = center.offset(dx, dy, dz);
            if (girl.level().getBlockState(pos).isAir()
                    && girl.level().getBlockState(pos.above()).isAir()
                    && girl.level().getBlockState(pos.below()).isSolid()) {
                girl.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, girl.getYRot(), girl.getXRot());
                girl.getNavigation().stop();
                return true;
            }
        }
        return false;
    }

    private static final class FollowOwnerGoal extends Goal {
        private final GirlEntity girl;
        private @Nullable Player owner;
        private int recalcTicks;

        private FollowOwnerGoal(GirlEntity girl) {
            this.girl = girl;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.girl.inScene() || !this.girl.isFollowing() || this.girl.isGoingHome()) {
                return false;
            }
            Optional<UUID> ownerId = this.girl.getOwnerUUID();
            if (ownerId.isEmpty()) {
                return false;
            }
            Player player = this.girl.level().getPlayerByUUID(ownerId.get());
            if (player == null || !player.isAlive() || player.isSpectator()) {
                return false;
            }
            this.owner = player;
            return this.girl.distanceToSqr(player) > 7.5D;
        }

        @Override
        public boolean canContinueToUse() {
            return !this.girl.inScene()
                    && this.girl.isFollowing()
                    && !this.girl.isGoingHome()
                    && this.owner != null
                    && this.owner.isAlive()
                    && !this.owner.isSpectator()
                    && this.girl.distanceToSqr(this.owner) > 4.0D;
        }

        @Override
        public void start() {
            this.recalcTicks = 0;
        }

        @Override
        public void stop() {
            this.owner = null;
            this.girl.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (this.owner == null) {
                return;
            }
            this.girl.getLookControl().setLookAt(this.owner, 10.0F, (float) this.girl.getMaxHeadXRot());
            if (--this.recalcTicks > 0) {
                return;
            }
            this.recalcTicks = 10;
            if (this.girl.distanceToSqr(this.owner) > 360.0D) {
                if (trySafeTeleportNear(this.girl, this.owner.blockPosition())) {
                    return;
                }
            }
            this.girl.getNavigation().moveTo(this.owner, 1.15D);
        }
    }

    private static final class GoHomeGoal extends Goal {
        private final GirlEntity girl;
        private int recalcTicks;
        private int stuckTicks;

        private GoHomeGoal(GirlEntity girl) {
            this.girl = girl;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.girl.inScene() || !this.girl.isGoingHome() || this.girl.getHomePos().isEmpty()) {
                return false;
            }
            return this.girl.blockPosition().distSqr(this.girl.getHomePos().get()) > 4.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return !this.girl.inScene()
                    && this.girl.isGoingHome()
                    && this.girl.getHomePos().isPresent()
                    && this.girl.blockPosition().distSqr(this.girl.getHomePos().get()) > 4.0D;
        }

        @Override
        public void start() {
            this.recalcTicks = 0;
            this.stuckTicks = 0;
        }

        @Override
        public void stop() {
            this.girl.getNavigation().stop();
        }

        @Override
        public void tick() {
            Optional<BlockPos> opt = this.girl.getHomePos();
            if (opt.isEmpty()) {
                this.girl.setGoingHome(false);
                return;
            }
            BlockPos home = opt.get();
            double distSq = this.girl.blockPosition().distSqr(home);
            if (distSq <= 5.0D) {
                this.girl.setGoingHome(false);
                this.girl.getNavigation().stop();
                if (this.girl.level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.HEART, this.girl.getX(), this.girl.getY() + 1.2D, this.girl.getZ(), 3, 0.3D, 0.3D, 0.3D, 0.05D);
                    sl.playSound(null, this.girl.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.7F, 1.2F);
                }
                return;
            }
            if (--this.recalcTicks <= 0) {
                this.recalcTicks = 15;
                boolean ok = this.girl.getNavigation().moveTo(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D, 1.05D);
                if (!ok || this.girl.getDeltaMovement().horizontalDistanceSqr() < 0.0005D) {
                    this.stuckTicks += 15;
                    if (this.stuckTicks >= 120 || distSq > 2304.0D) {
                        if (trySafeTeleportNear(this.girl, home)) {
                            this.girl.setGoingHome(false);
                        }
                        this.stuckTicks = 0;
                    }
                } else {
                    this.stuckTicks = 0;
                }
            }
        }
    }

    private static final class HomeBoundWanderGoal extends WaterAvoidingRandomStrollGoal {
        private final GirlEntity girl;

        private HomeBoundWanderGoal(GirlEntity girl, double speed) {
            super(girl, speed);
            this.girl = girl;
        }

        @Override
        public boolean canUse() {
            return !this.girl.inScene() && !this.girl.isFollowing() && !this.girl.isGoingHome() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !this.girl.inScene() && !this.girl.isFollowing() && !this.girl.isGoingHome() && super.canContinueToUse();
        }

        @Override
        protected @Nullable Vec3 getPosition() {
            Optional<BlockPos> home = this.girl.getHomePos();
            if (home.isPresent() && this.girl.blockPosition().distSqr(home.get()) > 256.0D) {
                return LandRandomPos.getPosTowards(this.girl, 10, 7, Vec3.atBottomCenterOf(home.get()));
            }
            return super.getPosition();
        }
    }

    private static final class ProtectOwnerGoal extends TargetGoal {
        private final GirlEntity girl;
        private @Nullable LivingEntity cachedTarget;
        private int timestamp;

        private ProtectOwnerGoal(GirlEntity girl) {
            super(girl, false);
            this.girl = girl;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            if (this.girl.inScene() || !this.girl.isGuarding() || this.girl.isGoingHome()) {
                return false;
            }
            Optional<UUID> ownerId = this.girl.getOwnerUUID();
            if (ownerId.isEmpty()) {
                return false;
            }
            Player owner = this.girl.level().getPlayerByUUID(ownerId.get());
            if (owner == null || !owner.isAlive()) {
                return false;
            }
            LivingEntity candidate = owner.getLastHurtByMob();
            int time = owner.getLastHurtByMobTimestamp();
            if (candidate == null || !candidate.isAlive() || candidate == this.girl || candidate == owner) {
                candidate = owner.getLastHurtMob();
                time = owner.getLastHurtMobTimestamp();
            }
            if (candidate == null || !candidate.isAlive() || candidate == this.girl || candidate == owner) {
                return false;
            }
            if (time == this.timestamp || (owner.tickCount - time) > 120) {
                return false;
            }
            if (this.girl.distanceToSqr(candidate) > 256.0D) {
                return false;
            }
            this.cachedTarget = candidate;
            this.timestamp = time;
            return true;
        }

        @Override
        public void start() {
            this.mob.setTarget(this.cachedTarget);
            super.start();
        }
    }
}
