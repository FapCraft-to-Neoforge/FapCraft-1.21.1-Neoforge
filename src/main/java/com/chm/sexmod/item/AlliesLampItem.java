package com.chm.sexmod.item;

import com.chm.sexmod.GirlType;
import com.chm.sexmod.SexMod;
import com.chm.sexmod.entity.GirlEntity;
import com.chm.sexmod.network.ModPayloads;
import com.chm.sexmod.registry.ModAttachments;
import com.chm.sexmod.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Лампа Элли: притирание запускает анимацию, частицы и призыв джинна с 3 желаниями. */
public final class AlliesLampItem extends Item implements GeoItem {
    public static final int MAX_WISHES = 3;
    public static final int SUMMON_TICKS = 95;
    public static final int PARTICLE_START_TICK = 45;
    private static final String USES_KEY = "sexmodUses";
    private static final RawAnimation RUB_ANIM = RawAnimation.begin().thenPlayAndHold("animation.lamp.rub");
    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.lamp.null");

    public static Consumer<Consumer<GeoRenderProvider>> clientRenderRegistrar = consumer -> {};
    public static BooleanSupplier isLocalPlayerRubbing = () -> false;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public AlliesLampItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    public static int getUses(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(USES_KEY);
    }

    public static void setUses(ItemStack stack, int uses) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(USES_KEY, Math.max(0, uses)));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int uses = getUses(stack);
        if (uses >= MAX_WISHES) {
            if (player instanceof ServerPlayer serverPlayer) {
                ModPayloads.sendNpcLine(serverPlayer, GirlType.ALLIE.russianName, "Желания в этой лампе закончились~");
            }
            return InteractionResultHolder.fail(stack);
        }
        if (player.getData(ModAttachments.LAMP_RUB_TICKS) >= 0) {
            return InteractionResultHolder.pass(stack);
        }
        player.setData(ModAttachments.LAMP_RUB_TICKS, 0);
        if (!level.isClientSide()) {
            SoundEvent bell = SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "misc.belljingle.belljingle0"));
            level.playSound(null, player.blockPosition(), bell, SoundSource.PLAYERS, 0.9F, 1.0F);
            if (player instanceof ServerPlayer serverPlayer) {
                ModPayloads.sendSyncLampRub(serverPlayer, true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public static void tickPlayer(Player player) {
        int ticks = player.getData(ModAttachments.LAMP_RUB_TICKS);
        if (ticks < 0) {
            return;
        }
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        ItemStack lamp = main.getItem() instanceof AlliesLampItem ? main
                : (off.getItem() instanceof AlliesLampItem ? off : ItemStack.EMPTY);
        if (lamp.isEmpty()) {
            player.setData(ModAttachments.LAMP_RUB_TICKS, -1);
            if (player instanceof ServerPlayer sp) {
                ModPayloads.sendSyncLampRub(sp, false);
            }
            return;
        }
        int next = ticks + 1;
        player.setData(ModAttachments.LAMP_RUB_TICKS, next);

        Vec3 target = summonPos(player);
        Level level = player.level();
        if (level.isClientSide() && next >= PARTICLE_START_TICK && next < SUMMON_TICKS) {
            float progress = (float) (next - PARTICLE_START_TICK) / (SUMMON_TICKS - PARTICLE_START_TICK);
            float eased = progress * progress * (3.0F - 2.0F * progress);
            double y = target.y + player.getEyeHeight() * (1.0D - eased);
            int count = Math.max(2, Math.round(eased * 10.0F));
            for (int i = 0; i < count; i++) {
                double dx = (level.random.nextDouble() - 0.5D) * 0.85D;
                double dy = (level.random.nextDouble() - 0.5D) * 0.65D;
                double dz = (level.random.nextDouble() - 0.5D) * 0.85D;
                level.addParticle(i % 2 == 0 ? ParticleTypes.ENCHANT : ParticleTypes.WITCH,
                        target.x + dx, y + dy, target.z + dz,
                        0.0D, 0.04D, 0.0D);
            }
        }

        if (!level.isClientSide() && next >= SUMMON_TICKS) {
            player.setData(ModAttachments.LAMP_RUB_TICKS, -1);
            if (player instanceof ServerPlayer serverPlayer) {
                ModPayloads.sendSyncLampRub(serverPlayer, false);
                summonAllie((ServerLevel) level, serverPlayer, lamp, target);
            }
        }
    }

    private static void summonAllie(ServerLevel level, ServerPlayer player, ItemStack lamp, Vec3 spawnPos) {
        int nextUses = Math.min(MAX_WISHES, getUses(lamp) + 1);
        setUses(lamp, nextUses);

        level.sendParticles(ParticleTypes.ENCHANT, spawnPos.x, spawnPos.y + 1.0D, spawnPos.z, 55, 0.45D, 0.65D, 0.45D, 0.12D);
        level.sendParticles(ParticleTypes.PORTAL, spawnPos.x, spawnPos.y + 1.0D, spawnPos.z, 35, 0.4D, 0.6D, 0.4D, 0.25D);
        level.playSound(null, spawnPos.x, spawnPos.y, spawnPos.z, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8F, 1.35F);

        GirlEntity allie = ModEntities.get(GirlType.ALLIE).create(level);
        if (allie == null) {
            return;
        }
        float yaw = Mth.wrapDegrees(player.getYRot() + 180.0F);
        allie.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, yaw, 0.0F);
        allie.setYBodyRot(yaw);
        allie.setYHeadRot(yaw);
        level.addFreshEntity(allie);

        boolean onSand = level.getBlockState(BlockPos.containing(spawnPos).below()).is(BlockTags.SAND);
        String clip = onSand ? "summon_sand" : (nextUses == 1 ? "summon" : "summon_normal");
        allie.startSummonScene(clip, player);
    }

    private static Vec3 summonPos(Player player) {
        Vec3 forward = Vec3.directionFromRotation(0.0F, player.getYHeadRot()).scale(2.0D);
        return player.position().add(forward);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int left = Math.max(0, MAX_WISHES - getUses(stack));
        tooltip.add(Component.translatable("item.sexmod.allies_lamp.desc"));
        tooltip.add(Component.translatable("item.sexmod.allies_lamp.wishes", left, MAX_WISHES));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "lamp", 2, state -> {
            ItemDisplayContext ctx = state.getData(DataTickets.ITEM_RENDER_PERSPECTIVE);
            boolean inHand = ctx == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                    || ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                    || ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                    || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
            if (inHand && isLocalPlayerRubbing.getAsBoolean()) {
                return state.setAndContinue(RUB_ANIM);
            }
            return state.setAndContinue(IDLE_ANIM);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        clientRenderRegistrar.accept(consumer);
    }
}
