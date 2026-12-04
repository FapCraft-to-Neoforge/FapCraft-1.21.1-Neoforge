package com.chm.sexmod.mixin;

import com.chm.sexmod.AnimationRepair;
import com.chm.sexmod.GeoRepair;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.loading.FileLoader;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Mixin(FileLoader.class)
public class FileLoaderMixin {
    @Inject(method = "getFileContents", at = @At("RETURN"), cancellable = true)
    private static void chm$repair(ResourceLocation location, ResourceManager manager, CallbackInfoReturnable<String> cir) {
        if (!"sexmod".equals(location.getNamespace())) {
            return;
        }
        String path = location.getPath();
        if (path.endsWith(".animation.json")) {
            String merged = mergeWithStockAnimations(path, cir.getReturnValue());
            cir.setReturnValue(AnimationRepair.repair(merged));
        } else if (path.endsWith(".geo.json")) {
            cir.setReturnValue(GeoRepair.repair(cir.getReturnValue()));
        }
    }

    /** Дополняет одно-клиповые сторонние ресурспаки недостающими клипами (idle/walk/strip) из мода. */
    private static String mergeWithStockAnimations(String path, String loadedJson) {
        try (InputStream stockStream = FileLoaderMixin.class.getResourceAsStream("/assets/sexmod/" + path)) {
            if (stockStream == null || loadedJson == null || loadedJson.isBlank()) {
                return loadedJson;
            }
            JsonObject loaded = JsonParser.parseString(loadedJson).getAsJsonObject();
            JsonObject stock = JsonParser.parseReader(new InputStreamReader(stockStream, StandardCharsets.UTF_8)).getAsJsonObject();
            if (!loaded.has("animations") || !stock.has("animations")) {
                return loadedJson;
            }
            JsonObject loadedAnims = loaded.getAsJsonObject("animations");
            JsonObject stockAnims = stock.getAsJsonObject("animations");
            if (loadedAnims.size() >= stockAnims.size()) {
                return loadedJson;
            }
            for (Map.Entry<String, JsonElement> entry : loadedAnims.entrySet()) {
                stockAnims.add(entry.getKey(), entry.getValue());
            }
            return stock.toString();
        } catch (Exception ignored) {
            return loadedJson;
        }
    }
}
