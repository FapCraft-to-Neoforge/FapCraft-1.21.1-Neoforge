package com.chm.sexmod.network;

import com.chm.sexmod.GirlActions;
import com.chm.sexmod.GirlSkins;
import com.chm.sexmod.GirlType;
import com.chm.sexmod.SexMod;
import com.chm.sexmod.entity.GirlEntity;
import com.chm.sexmod.registry.ModAttachments;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class ModPayloads {
    @FunctionalInterface
    public interface TriConsumer<A, B, C> {
        void accept(A a, B b, C c);
    }

    public static BiConsumer<String, String> onNpcLine = (speaker, text) -> {};
    public static Runnable onOpenTransformScreen = () -> {};
    public static TriConsumer<Integer, String, String> onSyncGirlForm = (entityId, girlTypeId, skinId) -> {};
    public static Consumer<Boolean> onSyncLampRub = rubbing -> {};

    public static final int CMD_OPEN_INVENTORY = 0;
    public static final int CMD_TOGGLE_FOLLOW = 1;
    public static final int CMD_SET_HOME = 2;
    public static final int CMD_GO_HOME = 3;
    public static final int CMD_TOGGLE_GUARD = 4;
    public static final int CMD_TOGGLE_ARMOR_HEAD = 10;
    public static final int CMD_TOGGLE_ARMOR_CHEST = 11;
    public static final int CMD_TOGGLE_ARMOR_LEGS = 12;
    public static final int CMD_TOGGLE_ARMOR_FEET = 13;

    public static final int ACTION_STRIP = -1;
    public static final int ACTION_DRESS = -2;

    private ModPayloads() {}

    public record ActionPayload(int entityId, int actionIndex) implements CustomPacketPayload {
        public static final Type<ActionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ActionPayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, ActionPayload::entityId,
                ByteBufCodecs.VAR_INT, ActionPayload::actionIndex,
                ActionPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private void handle(IPayloadContext context) {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer player
                        && player.isAlive()
                        && player.level().getEntity(this.entityId) instanceof GirlEntity girl
                        && girl.isAlive()
                        && player.distanceToSqr(girl) < 64.0D) {
                    if (this.actionIndex == ACTION_STRIP) {
                        girl.performAction(player, GirlActions.STRIP);
                    } else if (this.actionIndex == ACTION_DRESS) {
                        girl.performAction(player, GirlActions.DRESS);
                    } else {
                        GirlActions.Action action = GirlActions.byIndex(girl.girlType(), this.actionIndex);
                        if (action != null) {
                            girl.performAction(player, action.id());
                        }
                    }
                }
            });
        }
    }

    public record SelectSkinPayload(int entityId, int skinIndex) implements CustomPacketPayload {
        public static final Type<SelectSkinPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "select_skin"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SelectSkinPayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SelectSkinPayload::entityId,
                ByteBufCodecs.VAR_INT, SelectSkinPayload::skinIndex,
                SelectSkinPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private void handle(IPayloadContext context) {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer player
                        && player.isAlive()
                        && player.level().getEntity(this.entityId) instanceof GirlEntity girl
                        && girl.isAlive()
                        && player.distanceToSqr(girl) < 64.0D) {
                    GirlSkins.SkinVariant variant = GirlSkins.byIndex(girl.girlType(), this.skinIndex);
                    if (variant != null) {
                        girl.setSkinId(variant.id());
                    }
                }
            });
        }
    }

    public record AdvancePayload() implements CustomPacketPayload {
        public static final Type<AdvancePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "advance"));
        public static final StreamCodec<RegistryFriendlyByteBuf, AdvancePayload> STREAM_CODEC =
                StreamCodec.unit(new AdvancePayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private void handle(IPayloadContext context) {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer player
                        && player.isAlive()
                        && player.getVehicle() instanceof GirlEntity girl
                        && girl.isAlive()) {
                    girl.toggleSpeedByPlayer(player);
                }
            });
        }
    }

    public record ThrustPayload(boolean triggerFinish) implements CustomPacketPayload {
        public static final Type<ThrustPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "thrust"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ThrustPayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, ThrustPayload::triggerFinish,
                ThrustPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private void handle(IPayloadContext context) {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer player
                        && player.isAlive()
                        && player.getVehicle() instanceof GirlEntity girl
                        && girl.isAlive()) {
                    girl.thrustByPlayer(player, this.triggerFinish);
                }
            });
        }
    }

    public record NpcLinePayload(String speaker, String text) implements CustomPacketPayload {
        public static final Type<NpcLinePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "npc_line"));
        public static final StreamCodec<RegistryFriendlyByteBuf, NpcLinePayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(64), NpcLinePayload::speaker,
                ByteBufCodecs.stringUtf8(256), NpcLinePayload::text,
                NpcLinePayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private void handle(IPayloadContext context) {
            context.enqueueWork(() -> onNpcLine.accept(this.speaker, this.text));
        }
    }

    public record SelectGirlFormPayload(int formIndex, int skinIndex) implements CustomPacketPayload {
        public static final Type<SelectGirlFormPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "select_girl_form"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SelectGirlFormPayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SelectGirlFormPayload::formIndex,
                ByteBufCodecs.VAR_INT, SelectGirlFormPayload::skinIndex,
                SelectGirlFormPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private void handle(IPayloadContext context) {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer player && player.isAlive()) {
                    GirlType[] types = GirlType.values();
                    GirlType valid = this.formIndex >= 0 && this.formIndex < types.length ? types[this.formIndex] : null;
                    String normalized = valid == null ? "" : valid.id;
                    GirlSkins.SkinVariant skin = valid == null ? null : GirlSkins.byIndex(valid, this.skinIndex);
                    String normalizedSkin = skin == null ? "" : skin.id();
                    player.setData(ModAttachments.GIRL_FORM, normalized);
                    player.setData(ModAttachments.GIRL_SKIN, normalizedSkin);
                    syncGirlFormToTrackingAndSelf(player);
                }
            });
        }
    }

    public record SyncGirlFormPayload(int entityId, String girlTypeId, String skinId) implements CustomPacketPayload {
        public static final Type<SyncGirlFormPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "sync_girl_form"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncGirlFormPayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SyncGirlFormPayload::entityId,
                ByteBufCodecs.stringUtf8(32), SyncGirlFormPayload::girlTypeId,
                ByteBufCodecs.stringUtf8(64), SyncGirlFormPayload::skinId,
                SyncGirlFormPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private void handle(IPayloadContext context) {
            context.enqueueWork(() -> onSyncGirlForm.accept(this.entityId, this.girlTypeId, this.skinId));
        }
    }

    public record OpenTransformScreenPayload() implements CustomPacketPayload {
        public static final Type<OpenTransformScreenPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "open_transform"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenTransformScreenPayload> STREAM_CODEC =
                StreamCodec.unit(new OpenTransformScreenPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private void handle(IPayloadContext context) {
            context.enqueueWork(() -> onOpenTransformScreen.run());
        }
    }

    public record SyncLampRubPayload(boolean rubbing) implements CustomPacketPayload {
        public static final Type<SyncLampRubPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "sync_lamp_rub"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncLampRubPayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, SyncLampRubPayload::rubbing,
                SyncLampRubPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private void handle(IPayloadContext context) {
            context.enqueueWork(() -> onSyncLampRub.accept(this.rubbing));
        }
    }

    public record CompanionCommandPayload(int entityId, int commandId) implements CustomPacketPayload {
        public static final Type<CompanionCommandPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "companion_cmd"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CompanionCommandPayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, CompanionCommandPayload::entityId,
                ByteBufCodecs.VAR_INT, CompanionCommandPayload::commandId,
                CompanionCommandPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        private void handle(IPayloadContext context) {
            context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer player
                        && player.isAlive()
                        && player.level().getEntity(this.entityId) instanceof GirlEntity girl
                        && girl.isAlive()
                        && player.distanceToSqr(girl) < 64.0D) {
                    girl.handleCompanionCommand(player, this.commandId);
                }
            });
        }
    }

    @EventBusSubscriber(modid = SexMod.MOD_ID)
    public static final class Registrar {
        private Registrar() {}

        @SubscribeEvent
        public static void register(RegisterPayloadHandlersEvent event) {
            var registrar = event.registrar("6");
            registrar.playToServer(ActionPayload.TYPE, ActionPayload.STREAM_CODEC, ActionPayload::handle);
            registrar.playToServer(SelectSkinPayload.TYPE, SelectSkinPayload.STREAM_CODEC, SelectSkinPayload::handle);
            registrar.playToServer(AdvancePayload.TYPE, AdvancePayload.STREAM_CODEC, AdvancePayload::handle);
            registrar.playToServer(ThrustPayload.TYPE, ThrustPayload.STREAM_CODEC, ThrustPayload::handle);
            registrar.playToServer(SelectGirlFormPayload.TYPE, SelectGirlFormPayload.STREAM_CODEC, SelectGirlFormPayload::handle);
            registrar.playToServer(CompanionCommandPayload.TYPE, CompanionCommandPayload.STREAM_CODEC, CompanionCommandPayload::handle);
            registrar.playToClient(NpcLinePayload.TYPE, NpcLinePayload.STREAM_CODEC, NpcLinePayload::handle);
            registrar.playToClient(SyncGirlFormPayload.TYPE, SyncGirlFormPayload.STREAM_CODEC, SyncGirlFormPayload::handle);
            registrar.playToClient(OpenTransformScreenPayload.TYPE, OpenTransformScreenPayload.STREAM_CODEC, OpenTransformScreenPayload::handle);
            registrar.playToClient(SyncLampRubPayload.TYPE, SyncLampRubPayload.STREAM_CODEC, SyncLampRubPayload::handle);
        }
    }

    public static void sendAction(int entityId, int actionIndex) {
        PacketDistributor.sendToServer(new ActionPayload(entityId, actionIndex));
    }

    public static void sendCompanionCommand(int entityId, int commandId) {
        PacketDistributor.sendToServer(new CompanionCommandPayload(entityId, commandId));
    }

    public static void sendSelectSkin(int entityId, int skinIndex) {
        PacketDistributor.sendToServer(new SelectSkinPayload(entityId, skinIndex));
    }

    public static void sendAdvance() {
        PacketDistributor.sendToServer(new AdvancePayload());
    }

    public static void sendThrust(boolean triggerFinish) {
        PacketDistributor.sendToServer(new ThrustPayload(triggerFinish));
    }

    public static void sendSelectGirlForm(int formIndex, int skinIndex) {
        PacketDistributor.sendToServer(new SelectGirlFormPayload(formIndex, skinIndex));
    }

    public static void sendNpcLine(ServerPlayer player, String speaker, String text) {
        PacketDistributor.sendToPlayer(player, new NpcLinePayload(speaker, text));
    }

    public static void sendOpenTransformScreen(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new OpenTransformScreenPayload());
    }

    public static void sendSyncLampRub(ServerPlayer player, boolean rubbing) {
        PacketDistributor.sendToPlayer(player, new SyncLampRubPayload(rubbing));
    }

    public static void syncGirlFormToTrackingAndSelf(ServerPlayer player) {
        String form = player.getData(ModAttachments.GIRL_FORM);
        String skin = player.getData(ModAttachments.GIRL_SKIN);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new SyncGirlFormPayload(player.getId(), form, skin));
    }

    public static void syncGirlFormToWatcher(ServerPlayer target, ServerPlayer watcher) {
        String form = target.getData(ModAttachments.GIRL_FORM);
        String skin = target.getData(ModAttachments.GIRL_SKIN);
        PacketDistributor.sendToPlayer(watcher, new SyncGirlFormPayload(target.getId(), form, skin));
    }
}
