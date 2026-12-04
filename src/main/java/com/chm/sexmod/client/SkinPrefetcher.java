package com.chm.sexmod.client;

import com.chm.sexmod.GirlSkins;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.InputStream;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Фоновая предзагрузка текстур соседних (±1) скинов в Util.ioPool() с LRU-ограничением,
 * чтобы 4096x4096 DynamicTexture не переполняли нативную память (Out of memory).
 */
public final class SkinPrefetcher {
    private static final int MAX_CACHED_SKIN_TEXTURES = 16;
    private static final Set<ResourceLocation> IN_FLIGHT_OR_DONE = ConcurrentHashMap.newKeySet();
    private static final LinkedHashSet<ResourceLocation> LRU_SKINS = new LinkedHashSet<>();

    private SkinPrefetcher() {}

    public static void touchTexture(ResourceLocation loc) {
        if (loc == null || !loc.getPath().startsWith("skins/")) {
            return;
        }
        synchronized (LRU_SKINS) {
            LRU_SKINS.remove(loc);
            LRU_SKINS.add(loc);
            evictIfNeeded();
        }
    }

    private static void evictIfNeeded() {
        Minecraft mc = Minecraft.getInstance();
        TextureManager manager = mc.getTextureManager();
        while (LRU_SKINS.size() > MAX_CACHED_SKIN_TEXTURES) {
            Iterator<ResourceLocation> it = LRU_SKINS.iterator();
            if (!it.hasNext()) {
                break;
            }
            ResourceLocation oldest = it.next();
            it.remove();
            IN_FLIGHT_OR_DONE.remove(oldest);
            manager.release(oldest);
        }
    }

    public static void prefetchNeighbors(List<GirlSkins.SkinVariant> skins, int currentIndex) {
        if (skins == null || skins.size() <= 1) {
            return;
        }
        int[] offsets = {1, -1};
        for (int off : offsets) {
            int idx = Math.floorMod(currentIndex + off, skins.size());
            GirlSkins.SkinVariant variant = skins.get(idx);
            prefetchTexture(variant.texture());
        }
    }

    private static void prefetchTexture(ResourceLocation loc) {
        if (!loc.getPath().startsWith("skins/")) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        TextureManager manager = mc.getTextureManager();
        if (manager.getTexture(loc, null) != null) {
            touchTexture(loc);
            return;
        }
        if (!IN_FLIGHT_OR_DONE.add(loc)) {
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                Optional<Resource> res = mc.getResourceManager().getResource(loc);
                if (res.isEmpty()) {
                    IN_FLIGHT_OR_DONE.remove(loc);
                    return;
                }
                NativeImage image;
                try (InputStream is = res.get().open()) {
                    image = NativeImage.read(is);
                }
                mc.execute(() -> {
                    if (manager.getTexture(loc, null) == null) {
                        manager.register(loc, new DynamicTexture(image));
                    } else {
                        image.close();
                    }
                    touchTexture(loc);
                });
            } catch (Throwable ignored) {
                IN_FLIGHT_OR_DONE.remove(loc);
            }
        }, Util.ioPool());
    }
}
