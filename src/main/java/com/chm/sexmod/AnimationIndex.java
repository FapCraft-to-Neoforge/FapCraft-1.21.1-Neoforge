package com.chm.sexmod;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.RawAnimation;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Длины, флаги цикла и тайминги переключения одежды из оригинального JSON. */
public final class AnimationIndex {
    public record Clip(
            String fullName,
            float seconds,
            boolean loops,
            int switchTicks,
            RawAnimation loopAnim,
            RawAnimation onceAnim,
            Set<String> bones
    ) {
        public RawAnimation raw(boolean loop) {
            return loop ? this.loopAnim : this.onceAnim;
        }
    }

    private static final Map<GirlType, AnimationIndex> CACHE = new ConcurrentHashMap<>();
    private final Map<String, Clip> clips = new HashMap<>();

    private AnimationIndex(GirlType type) {
        try (InputStream stream = AnimationIndex.class.getResourceAsStream(type.animationClasspath)) {
            if (stream == null) {
                SexMod.LOGGER.error("Нет файла анимации {}", type.animationClasspath);
                return;
            }
            JsonObject animations = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonObject("animations");
            for (Map.Entry<String, JsonElement> entry : animations.entrySet()) {
                JsonObject clip = entry.getValue().getAsJsonObject();
                float length = clip.has("animation_length") ? clip.get("animation_length").getAsFloat() : 0.0F;
                boolean loops = false;
                if (clip.has("loop") && clip.get("loop").isJsonPrimitive()) {
                    var primitive = clip.get("loop").getAsJsonPrimitive();
                    loops = primitive.isBoolean() ? primitive.getAsBoolean() : "true".equalsIgnoreCase(primitive.getAsString());
                }
                int switchTicks = findOutfitSwitchTicks(clip);
                Set<String> bones = new HashSet<>();
                if (clip.has("bones") && clip.get("bones").isJsonObject()) {
                    for (String boneName : clip.getAsJsonObject("bones").keySet()) {
                        bones.add(boneName.toLowerCase(Locale.ROOT));
                    }
                }
                String shortName = entry.getKey().substring(entry.getKey().lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
                RawAnimation loopAnim = RawAnimation.begin().thenLoop(entry.getKey());
                RawAnimation onceAnim = RawAnimation.begin().thenPlay(entry.getKey());
                this.clips.putIfAbsent(shortName, new Clip(entry.getKey(), length, loops, switchTicks, loopAnim, onceAnim, Set.copyOf(bones)));
            }
        } catch (Exception exception) {
            SexMod.LOGGER.error("Не читается {}", type.animationClasspath, exception);
        }
    }

    private static int findOutfitSwitchTicks(JsonObject clip) {
        if (!clip.has("sound_effects") || !clip.get("sound_effects").isJsonObject()) {
            return -1;
        }
        for (Map.Entry<String, JsonElement> fx : clip.getAsJsonObject("sound_effects").entrySet()) {
            if (!fx.getValue().isJsonObject()) {
                continue;
            }
            JsonObject obj = fx.getValue().getAsJsonObject();
            if (!obj.has("effect") || !obj.get("effect").isJsonPrimitive()) {
                continue;
            }
            String effect = obj.get("effect").getAsString();
            if ("becomeNude".equals(effect) || "dress".equals(effect) || "undress".equals(effect)) {
                try {
                    return Math.max(1, Math.round(Float.parseFloat(fx.getKey()) * 20.0F));
                } catch (NumberFormatException ignored) {}
            }
        }
        return -1;
    }

    public static AnimationIndex get(GirlType type) {
        return CACHE.computeIfAbsent(type, AnimationIndex::new);
    }

    public @Nullable Clip clip(String shortName) {
        return this.clips.get(shortName.toLowerCase());
    }

    public boolean has(String shortName) {
        return this.clips.containsKey(shortName.toLowerCase());
    }
}
