package com.chm.sexmod.client;

import com.chm.sexmod.GirlSkins;
import com.chm.sexmod.GirlType;
import com.chm.sexmod.SexMod;
import com.chm.sexmod.entity.GirlEntity;
import com.chm.sexmod.item.AlliesLampItem;
import com.chm.sexmod.network.ModPayloads;
import com.chm.sexmod.registry.ModAttachments;
import com.chm.sexmod.registry.ModEntities;
import com.chm.sexmod.registry.ModMenus;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import org.lwjgl.glfw.GLFW;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@SuppressWarnings("removal")
@EventBusSubscriber(modid = SexMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SexModClient {
    public static final KeyMapping ADVANCE = new KeyMapping(
            "key.sexmod.advance",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_I,
            "key.category.sexmod.main");

    public static final KeyMapping FREECAM = new KeyMapping(
            "key.sexmod.freecam",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.category.sexmod.main");

    private SexModClient() {}

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        AlliesLampItem.clientRenderRegistrar = consumer -> consumer.accept(new GeoRenderProvider() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new AlliesLampRenderer();
                }
                return this.renderer;
            }
        });
        AlliesLampItem.isLocalPlayerRubbing = () -> {
            Minecraft mc = Minecraft.getInstance();
            return mc.player != null && mc.player.getData(ModAttachments.LAMP_RUB_TICKS) >= 0;
        };
        GirlEntity.openMenu = girl -> {
            SceneCamera.aim();
            Minecraft.getInstance().setScreen(new ActionScreen(girl));
        };
        GirlEntity.playCue = (girl, cue) -> {
            CueSounds.play(girl, cue);
            NpcChatOverlay.pushCue(girl.girlType(), cue);
        };
        ModPayloads.onNpcLine = NpcChatOverlay::push;
        ModPayloads.onOpenTransformScreen = () -> Minecraft.getInstance().setScreen(new TransformScreen());
        ModPayloads.onSyncGirlForm = (entityId, girlTypeId, skinId) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null && mc.level.getEntity(entityId) instanceof Player player) {
                player.setData(ModAttachments.GIRL_FORM, girlTypeId);
                player.setData(ModAttachments.GIRL_SKIN, skinId);
                if (girlTypeId.isEmpty()) {
                    ClientGameEvents.clearProxy(player.getUUID());
                }
            }
        };
        ModPayloads.onSyncLampRub = rubbing -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                mc.player.setData(ModAttachments.LAMP_RUB_TICKS, rubbing ? 0 : -1);
            }
        };
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        for (GirlType type : GirlType.values()) {
            event.registerEntityRenderer(ModEntities.get(type), GirlRenderer::new);
        }
    }

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent event) {
        event.register(ADVANCE);
        event.register(FREECAM);
    }

    @SubscribeEvent
    public static void menuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.GIRL_INVENTORY.get(), GirlInventoryScreen::new);
    }

    @SubscribeEvent
    public static void loadComplete(FMLLoadCompleteEvent event) {
        event.enqueueWork(ClientGameEvents::startPrewarm);
    }
}

@EventBusSubscriber(modid = SexMod.MOD_ID, value = Dist.CLIENT)
final class ClientGameEvents {
    private static final EquipmentSlot[] PROXY_SLOTS = new EquipmentSlot[]{
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND,
            EquipmentSlot.OFFHAND
    };
    private static final Map<UUID, GirlEntity> TRANSFORM_PROXIES = new HashMap<>();
    private static int activeGirlId = -1;
    private static int thrustCooldown = 0;
    private static boolean wasJumpDown = false;
    private static boolean wasAdvanceDown = false;
    private static boolean wasFreecamDown = false;
    private static int prewarmIndex = -1;

    static void startPrewarm() {
        prewarmIndex = 0;
    }

    private static void prewarmTick(Minecraft client) {
        if (prewarmIndex < 0) {
            return;
        }
        var textures = GirlSkins.allTextures();
        if (prewarmIndex >= textures.size()) {
            prewarmIndex = -1;
            return;
        }
        var manager = client.getTextureManager();
        int end = Math.min(textures.size(), prewarmIndex + 2);
        for (int i = prewarmIndex; i < end; i++) {
            manager.getTexture(textures.get(i));
        }
        prewarmIndex = end;
    }

    private ClientGameEvents() {}

    static void clearProxy(UUID uuid) {
        TRANSFORM_PROXIES.remove(uuid);
    }

    private static GirlEntity getOrCreateProxy(Player player, GirlType form) {
        GirlEntity proxy = TRANSFORM_PROXIES.get(player.getUUID());
        if (proxy == null || proxy.girlType() != form || proxy.level() != player.level()) {
            proxy = ModEntities.get(form).create(player.level());
            if (proxy == null) {
                return null;
            }
            proxy.setDressed(true);
            proxy.setSilent(true);
            TRANSFORM_PROXIES.put(player.getUUID(), proxy);
        }
        return proxy;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            TRANSFORM_PROXIES.clear();
            prewarmTick(client);
            SceneCamera.stopFreecam(client);
            wasFreecamDown = false;
            return;
        }
        prewarmTick(client);
        if (client.player.tickCount % 200 == 0 && !TRANSFORM_PROXIES.isEmpty()) {
            TRANSFORM_PROXIES.entrySet().removeIf(entry ->
                    entry.getValue().level() != client.level
                            || (client.level != null && client.level.getPlayerByUUID(entry.getKey()) == null));
        }
        if (thrustCooldown > 0) {
            thrustCooldown--;
        }
        if (client.player.getVehicle() instanceof GirlEntity girl) {
            boolean freecamDown = SexModClient.FREECAM.isDown();
            while (SexModClient.FREECAM.consumeClick()) {}
            if (freecamDown && !wasFreecamDown && client.screen == null) {
                SceneCamera.toggleFreecam(client, girl);
            }
            wasFreecamDown = freecamDown;
            if (girl.getId() != activeGirlId) {
                activeGirlId = girl.getId();
                SceneCamera.aim();
            }
            boolean advanceDown = SexModClient.ADVANCE.isDown();
            while (SexModClient.ADVANCE.consumeClick()) {}
            if (advanceDown && !wasAdvanceDown) {
                ModPayloads.sendAdvance();
            }
            wasAdvanceDown = advanceDown;
            boolean jumpClicked = client.options.keyJump.consumeClick();
            boolean jumpDown = client.options.keyJump.isDown();
            boolean freshPress = jumpClicked || (jumpDown && !wasJumpDown);
            wasJumpDown = jumpDown;

            if (freshPress && girl.getHorny() >= 100.0F) {
                HornyMeterOverlay.onThrust();
                ModPayloads.sendThrust(true);
                thrustCooldown = 8;
            } else if ((freshPress || jumpDown) && thrustCooldown <= 0) {
                thrustCooldown = 5;
                HornyMeterOverlay.onThrust();
                ModPayloads.sendThrust(false);
            }
        } else {
            SceneCamera.stopFreecam(client);
            activeGirlId = -1;
            wasJumpDown = false;
            wasAdvanceDown = false;
            wasFreecamDown = false;
            while (SexModClient.ADVANCE.consumeClick()) {}
            while (SexModClient.FREECAM.consumeClick()) {}
        }
    }

    @SubscribeEvent
    public static void suppressMovement(MovementInputUpdateEvent event) {
        Minecraft client = Minecraft.getInstance();
        if (SceneCamera.isFreecam()) {
            var in = event.getInput();
            if (client.screen == null) {
                SceneCamera.stepFreecam(
                        in.forwardImpulse,
                        in.leftImpulse,
                        client.options.keySprint.isDown());
            } else {
                SceneCamera.stepFreecam(0.0F, 0.0F, false);
            }
            in.forwardImpulse = 0.0F;
            in.leftImpulse = 0.0F;
            in.jumping = false;
            return;
        }
        if (client.player != null && client.player.getVehicle() instanceof GirlEntity) {
            event.getInput().forwardImpulse = 0.0F;
            event.getInput().leftImpulse = 0.0F;
            event.getInput().jumping = false;
        }
    }

    @SubscribeEvent
    public static void renderOverlay(RenderGuiEvent.Post event) {
        HornyMeterOverlay.render(event.getGuiGraphics());
        NpcChatOverlay.render(event.getGuiGraphics());
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        activeGirlId = -1;
        thrustCooldown = 0;
        wasJumpDown = false;
        TRANSFORM_PROXIES.clear();
        SceneCamera.reset();
        HornyMeterOverlay.reset();
        NpcChatOverlay.clear();
    }

    @SubscribeEvent
    public static void renderPlayerOverride(RenderPlayerEvent.Pre event) {
        if (TransformScreen.renderingHumanPreview) {
            return;
        }
        Player player = event.getEntity();
        if (player.getVehicle() instanceof GirlEntity) {
            event.setCanceled(true);
            return;
        }
        GirlType form = GirlType.byId(player.getData(ModAttachments.GIRL_FORM));
        if (form == null) {
            return;
        }
        GirlEntity proxy = getOrCreateProxy(player, form);
        if (proxy == null) {
            return;
        }

        String skinId = player.getData(ModAttachments.GIRL_SKIN);
        if (!skinId.equals(proxy.getSkinId())) {
            proxy.setSkinId(skinId);
        }
        proxy.setPos(player.getX(), player.getY(), player.getZ());
        proxy.xo = player.xo;
        proxy.yo = player.yo;
        proxy.zo = player.zo;
        proxy.setYRot(player.getYRot());
        proxy.yRotO = player.yRotO;
        proxy.setXRot(player.getXRot());
        proxy.xRotO = player.xRotO;
        proxy.yBodyRot = player.yBodyRot;
        proxy.yBodyRotO = player.yBodyRotO;
        proxy.yHeadRot = player.yHeadRot;
        proxy.yHeadRotO = player.yHeadRotO;
        proxy.tickCount = player.tickCount;
        proxy.setOnGround(player.onGround());

        for (EquipmentSlot slot : PROXY_SLOTS) {
            ItemStack playerStack = player.getItemBySlot(slot);
            if (!ItemStack.matches(proxy.getItemBySlot(slot), playerStack)) {
                proxy.setItemSlot(slot, playerStack);
            }
        }

        float pt = event.getPartialTick();
        boolean moving = player.getDeltaMovement().horizontalDistanceSqr() > 0.0004D
                || player.walkAnimation.speed(pt) > 0.06F;
        boolean swinging = player.swinging || player.getAttackAnim(pt) > 0.0F;
        ItemStack useItem = player.isUsingItem() ? player.getUseItem() : ItemStack.EMPTY;
        boolean usingBow = useItem.getItem() instanceof BowItem;
        boolean usingCrossbow = useItem.getItem() instanceof CrossbowItem;
        boolean blocking = useItem.getItem() instanceof ShieldItem;
        boolean swimming = player.isSwimming() || player.isInWater();
        float bodyYaw = Mth.rotLerp(pt, player.yBodyRotO, player.yBodyRot);
        float headYaw = Mth.rotLerp(pt, player.yHeadRotO, player.yHeadRot);
        float pitch = Mth.lerp(pt, player.xRotO, player.getXRot());
        float netYaw = Mth.wrapDegrees(headYaw - bodyYaw);
        float rotY = Mth.rotLerp(pt, player.yRotO, player.getYRot());
        proxy.setProxyPose(
                moving,
                pitch,
                netYaw,
                swinging,
                player.isCrouching(),
                player.isSprinting(),
                usingBow,
                usingCrossbow,
                blocking,
                swimming);

        event.setCanceled(true);
        Minecraft mc = Minecraft.getInstance();
        renderEntityDirect(
                mc.getEntityRenderDispatcher(),
                proxy,
                rotY,
                pt,
                event.getPoseStack(),
                event.getMultiBufferSource(),
                event.getPackedLight());
    }

    @SubscribeEvent
    public static void renderFirstPersonHand(RenderHandEvent event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !event.getItemStack().isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (SceneCamera.isFreecam()) {
            event.setCanceled(true);
            return;
        }
        if (mc.player == null || mc.player.getVehicle() instanceof GirlEntity) {
            return;
        }
        GirlType form = GirlType.byId(mc.player.getData(ModAttachments.GIRL_FORM));
        if (form == null) {
            return;
        }
        event.setCanceled(true);
        GirlRenderer.renderFirstPersonArm(
                form,
                mc.player.getData(ModAttachments.GIRL_SKIN),
                event.getHand(),
                event.getPoseStack(),
                event.getMultiBufferSource(),
                event.getPackedLight(),
                event.getSwingProgress(),
                event.getEquipProgress());
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> void renderEntityDirect(
            EntityRenderDispatcher dispatcher,
            T entity,
            float yaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        EntityRenderer<T> renderer = (EntityRenderer<T>) dispatcher.getRenderer(entity);
        renderer.render(entity, yaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @SubscribeEvent
    public static void hideArm(RenderArmEvent event) {
        Minecraft client = Minecraft.getInstance();
        if (SceneCamera.isFreecam() || (client.player != null && client.player.getVehicle() instanceof GirlEntity)) {
            event.setCanceled(true);
        }
    }
}
