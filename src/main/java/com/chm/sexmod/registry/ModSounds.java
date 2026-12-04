package com.chm.sexmod.registry;

import com.chm.sexmod.SexMod;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class ModSounds {
    private ModSounds() {}

    public static void register(IEventBus bus) {
        bus.addListener(ModSounds::onRegister);
    }

    private static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.SOUND_EVENT)) {
            return;
        }
        try (var reader = new InputStreamReader(
                ModSounds.class.getResourceAsStream("/assets/sexmod/sounds.json"), StandardCharsets.UTF_8)) {
            JsonObject sounds = JsonParser.parseReader(reader).getAsJsonObject();
            event.register(Registries.SOUND_EVENT, helper -> {
                for (String key : sounds.keySet()) {
                    ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, key);
                    helper.register(id, SoundEvent.createVariableRangeEvent(id));
                }
            });
        } catch (Exception exception) {
            SexMod.LOGGER.error("Не удалось зарегистрировать звуки", exception);
        }
    }
}
