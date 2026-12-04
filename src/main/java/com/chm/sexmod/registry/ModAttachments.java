package com.chm.sexmod.registry;

import com.chm.sexmod.SexMod;
import com.mojang.serialization.Codec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Хранит облик превращения игрока (тип + скин) и состояние потирания лампы Элли. */
public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, SexMod.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> GIRL_FORM = ATTACHMENTS.register(
            "girl_form",
            () -> AttachmentType.builder(() -> "").serialize(Codec.STRING).copyOnDeath().build()
    );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<String>> GIRL_SKIN = ATTACHMENTS.register(
            "girl_skin",
            () -> AttachmentType.builder(() -> "").serialize(Codec.STRING).copyOnDeath().build()
    );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> LAMP_RUB_TICKS = ATTACHMENTS.register(
            "lamp_rub_ticks",
            () -> AttachmentType.builder(() -> -1).build()
    );

    private ModAttachments() {}

    public static void register(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }
}
