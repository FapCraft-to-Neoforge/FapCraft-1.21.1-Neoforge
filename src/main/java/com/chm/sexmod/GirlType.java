package com.chm.sexmod;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Персонажи оригинального мода. Пути совпадают с ресурспаками 1.12.2:
 * assets/sexmod/geo, animations и textures/entity.
 */
public enum GirlType {
    JENNY("jenny", "Дженни", "geo/jenny/jennydressed.geo.json", "geo/jenny/jennynude.geo.json",
            "animations/jenny/jenny.animation.json", "textures/entity/jenny/jenny.png", "textures/entity/jenny/hand.png",
            0.49F, 1.95F, 0x322600, 0xC11605),
    ELLIE("ellie", "Элли", "geo/ellie/dressed.geo.json", "geo/ellie/nude.geo.json",
            "animations/ellie/ellie.animation.json", "textures/entity/ellie/ellie.png", "textures/entity/ellie/hand.png",
            0.49F, 1.95F, 0x161616, 0x980000),
    BIA("bia", "Биа", "geo/bia/biadressed.geo.json", "geo/bia/bianude.geo.json",
            "animations/bia/bia.animation.json", "textures/entity/bia/bia.png", "textures/entity/bia/hand.png",
            0.49F, 1.65F, 0x724D70, 0x6EB24B),
    BEE("bee", "Би", "geo/bee/bee.geo.json", null,
            "animations/bee/bee.animation.json", "textures/entity/bee/bee.png", "textures/entity/bee/hand.png",
            0.49F, 1.50F, 0xFED268, 0x432ADB),
    ALLIE("allie", "Элли-джинн", "geo/allie/allie.geo.json", null,
            "animations/allie/allie.animation.json", "textures/entity/allie/allie.png", "textures/entity/allie/hand.png",
            0.49F, 1.90F, 0x5FD5AF, 0xD8B899),
    LUNA("luna", "Луна", "geo/cat/cat.geo.json", null,
            "animations/cat/cat.animation.json", "textures/entity/cat/cat.png", "textures/entity/cat/hand.png",
            0.49F, 1.80F, 0x784A7B, 0x792946),
    SLIME("slime", "Девушка-слизень", "geo/slime/dressed.geo.json", "geo/slime/nude.geo.json",
            "animations/slime/slime.animation.json", "textures/entity/slime/slime.png", "textures/entity/slime/hand.png",
            0.49F, 1.80F, 0xC8EE24, 0x7DC42A),
    GALATH("galath", "Галат", "geo/galath/galath.geo.json", null,
            "animations/galath/galath.animation.json", "textures/entity/galath/galath.png", "textures/entity/galath/hand.png",
            0.60F, 1.95F, 0xFF0000, 0xFF0000),
    MANGLELIE("manglelie", "Манглели", "geo/manglelie/manglelie.geo.json", null,
            "animations/manglelie/manglelie.animation.json", "textures/entity/manglelie/manglelie.png", "textures/entity/manglelie/hand.png",
            0.49F, 1.80F, 0xF9F9F9, 0x817316),
    KOBOLD("kobold", "Кобольд", "geo/kobold/kobold.geo.json", null,
            "animations/kobold/kobold.animation.json", "textures/entity/kobold/kobold.png", "textures/entity/kobold/hand.png",
            0.50F, 0.99F, 0x783F69, 0xE7B36E),
    GOBLIN("goblin", "Гоблин", "geo/goblin/goblin.geo.json", null,
            "animations/goblin/goblin.animation.json", "textures/entity/goblin/goblin.png", "textures/entity/goblin/hand.png",
            0.50F, 0.99F, 0x009A00, 0x004C00);

    public final String id;
    public final String russianName;
    public final ResourceLocation model;
    public final @Nullable ResourceLocation nudeModel;
    public final ResourceLocation animations;
    public final ResourceLocation texture;
    public final ResourceLocation handTexture;
    public final String animationClasspath;
    public final float width;
    public final float height;
    public final int eggPrimary;
    public final int eggSecondary;

    GirlType(String id, String russianName, String model, @Nullable String nudeModel, String animations, String texture, String handTexture,
             float width, float height, int eggPrimary, int eggSecondary) {
        this.id = id;
        this.russianName = russianName;
        this.model = ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, model);
        this.nudeModel = nudeModel == null ? null : ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, nudeModel);
        this.animations = ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, animations);
        this.texture = ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, texture);
        this.handTexture = ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, handTexture);
        this.animationClasspath = "/assets/sexmod/" + animations;
        this.width = width;
        this.height = height;
        this.eggPrimary = eggPrimary;
        this.eggSecondary = eggSecondary;
    }

    public boolean hasOutfit() {
        return this.nudeModel != null || this == LUNA;
    }

    public static @Nullable GirlType byId(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        for (GirlType type : values()) {
            if (type.id.equalsIgnoreCase(id)) {
                return type;
            }
        }
        return null;
    }
}
