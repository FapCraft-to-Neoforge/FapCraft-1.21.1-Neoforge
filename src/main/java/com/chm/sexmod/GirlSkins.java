package com.chm.sexmod;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Вшитые скины и модели из ресурспаков: загружаются лениво в GeckoLib только при выборе. */
public final class GirlSkins {
    public record SkinVariant(
            String id,
            String displayName,
            ResourceLocation model,
            @Nullable ResourceLocation nudeModel,
            ResourceLocation texture,
            ResourceLocation handTexture
    ) {}

    private static final Map<GirlType, List<SkinVariant>> SKINS = new EnumMap<>(GirlType.class);
    private static final Map<String, Set<String>> GEO_BONES_CACHE = new ConcurrentHashMap<>();

    static {
        for (GirlType type : GirlType.values()) {
            SKINS.put(type, List.of(stock(type)));
        }

        SKINS.put(GirlType.JENNY, List.of(
                stock(GirlType.JENNY),
                custom(GirlType.JENNY, "vivian", "Vivian", true, true, true),
                custom(GirlType.JENNY, "wolffy", "Wolffy", true, true, true),
                custom(GirlType.JENNY, "pomni", "Pomni", true, true, true),
                custom(GirlType.JENNY, "halloween", "Хэллоуин", true, true, true),
                custom(GirlType.JENNY, "ellen_joe", "Ellen Joe", true, true, true),
                custom(GirlType.JENNY, "zhu_yuan", "Zhu Yuan", true, true, true),
                custom(GirlType.JENNY, "mita", "Mita", true, true, true),
                custom(GirlType.JENNY, "marin", "Marin Kitagawa", true, true, true),
                custom(GirlType.JENNY, "astolfo", "Astolfo", true, true, true),
                custom(GirlType.JENNY, "creeper", "Creeper Girl", true, true, true),
                custom(GirlType.JENNY, "nurse", "Медсестра", true, true, true),
                custom(GirlType.JENNY, "jane_doe", "Jane Doe", true, true, true),
                custom(GirlType.JENNY, "yixi", "Yi Xi", true, true, true),
                custom(GirlType.JENNY, "alex_bunny", "Alex Bunny", true, true, true)
        ));

        SKINS.put(GirlType.ELLIE, List.of(
                stock(GirlType.ELLIE),
                custom(GirlType.ELLIE, "ceasar", "Ceasar King", true, true, true),
                custom(GirlType.ELLIE, "icequeen", "Ice Queen", true, true, true),
                custom(GirlType.ELLIE, "nikusa", "Nikusa", true, true, true),
                custom(GirlType.ELLIE, "uzuna", "Uzuna Shika", true, true, true),
                custom(GirlType.ELLIE, "yayoi", "Yayoi Kusakabe", true, true, true),
                custom(GirlType.ELLIE, "shygal", "Shygal", true, true, true),
                custom(GirlType.ELLIE, "arthette", "Arthette", true, true, true),
                custom(GirlType.ELLIE, "ellie6", "Ellie Alt", true, true, true),
                custom(GirlType.ELLIE, "halloween", "Хэллоуин", true, true, true),
                custom(GirlType.ELLIE, "office_lady", "Офис-леди", true, true, true),
                custom(GirlType.ELLIE, "specter", "Specter", true, true, true),
                custom(GirlType.ELLIE, "rize", "Rize Kamishiro", true, true, true)
        ));

        SKINS.put(GirlType.BIA, List.of(
                stock(GirlType.BIA),
                custom(GirlType.BIA, "mimi", "Mimi", true, true, true),
                custom(GirlType.BIA, "hutao", "Hu Tao", true, true, true),
                custom(GirlType.BIA, "halloween", "Хэллоуин", true, true, true),
                custom(GirlType.BIA, "furina", "Furina", true, true, true),
                custom(GirlType.BIA, "frieren", "Frieren", true, true, true),
                custom(GirlType.BIA, "arlecchino", "Arlecchino", true, true, true),
                custom(GirlType.BIA, "sparkle", "Sparkle", true, true, true),
                custom(GirlType.BIA, "tomimi", "Tomimi", true, true, true)
        ));

        SKINS.put(GirlType.LUNA, List.of(
                stock(GirlType.LUNA),
                custom(GirlType.LUNA, "ankha", "Ankha", true, false, true),
                custom(GirlType.LUNA, "ankha_goth", "Ankha Goth", true, false, true),
                custom(GirlType.LUNA, "temmie", "Temmie", true, false, true),
                custom(GirlType.LUNA, "sylveon", "Sylveon", true, false, true),
                custom(GirlType.LUNA, "zoologist", "Zoologist", false, false, true),
                custom(GirlType.LUNA, "halloween", "Хэллоуин", true, false, true),
                custom(GirlType.LUNA, "sopherina", "Sopherina", true, false, true)
        ));

        SKINS.put(GirlType.ALLIE, List.of(
                stock(GirlType.ALLIE),
                custom(GirlType.ALLIE, "sakado", "Sakado", true, false, true),
                custom(GirlType.ALLIE, "halloween", "Хэллоуин", true, false, true)
        ));

        SKINS.put(GirlType.BEE, List.of(
                stock(GirlType.BEE),
                custom(GirlType.BEE, "celeste", "Celeste", true, false, true),
                custom(GirlType.BEE, "poison_queen", "Poison Queen", true, false, true),
                custom(GirlType.BEE, "halloween", "Хэллоуин", true, false, true)
        ));

        SKINS.put(GirlType.GOBLIN, List.of(
                stock(GirlType.GOBLIN),
                custom(GirlType.GOBLIN, "hellokitty", "Hello Kitty", true, false, true)
        ));

        SKINS.put(GirlType.SLIME, List.of(
                stock(GirlType.SLIME),
                custom(GirlType.SLIME, "vanilla", "Vanilla Slime", true, true, true)
        ));

        SKINS.put(GirlType.GALATH, List.of(
                stock(GirlType.GALATH),
                custom(GirlType.GALATH, "albedo", "Albedo", true, false, true),
                custom(GirlType.GALATH, "halloween", "Хэллоуин", true, false, true)
        ));

        loadExtraSkins();

        // Прогреваем при старте только 11 базовых текстур; 250+ кастомных скинов грузятся строго лениво при выборе.
        Set<ResourceLocation> uniqueTex = new LinkedHashSet<>();
        for (GirlType type : GirlType.values()) {
            uniqueTex.add(type.texture);
            uniqueTex.add(type.handTexture);
        }
        ALL_TEXTURES = List.copyOf(uniqueTex);
    }

    private static void loadExtraSkins() {
        try (InputStream stream = GirlSkins.class.getResourceAsStream("/assets/sexmod/skins_extra.json")) {
            if (stream == null) {
                return;
            }
            JsonElement root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            if (!root.isJsonArray()) {
                return;
            }
            Map<GirlType, List<SkinVariant>> mutable = new EnumMap<>(GirlType.class);
            Map<GirlType, Set<String>> seenIds = new EnumMap<>(GirlType.class);
            for (GirlType type : GirlType.values()) {
                List<SkinVariant> list = new ArrayList<>(SKINS.getOrDefault(type, List.of()));
                mutable.put(type, list);
                Set<String> ids = new HashSet<>();
                for (SkinVariant v : list) {
                    ids.add(v.id().toLowerCase());
                }
                seenIds.put(type, ids);
            }
            for (JsonElement el : root.getAsJsonArray()) {
                if (!el.isJsonObject()) {
                    continue;
                }
                JsonObject obj = el.getAsJsonObject();
                GirlType type = GirlType.byId(obj.has("type") ? obj.get("type").getAsString() : "");
                if (type == null || !obj.has("id") || !obj.has("texture")) {
                    continue;
                }
                String id = obj.get("id").getAsString();
                if (!seenIds.get(type).add(id.toLowerCase())) {
                    continue;
                }
                String name = obj.has("name") && !obj.get("name").isJsonNull() ? obj.get("name").getAsString() : id;
                ResourceLocation model = obj.has("model") && !obj.get("model").isJsonNull()
                        ? loc(obj.get("model").getAsString()) : type.model;
                ResourceLocation nude = obj.has("nude") && !obj.get("nude").isJsonNull()
                        ? loc(obj.get("nude").getAsString()) : type.nudeModel;
                ResourceLocation texture = loc(obj.get("texture").getAsString());
                ResourceLocation hand = obj.has("hand") && !obj.get("hand").isJsonNull()
                        ? loc(obj.get("hand").getAsString()) : type.handTexture;
                mutable.get(type).add(new SkinVariant(id, name, model, nude, texture, hand));
            }
            for (GirlType type : GirlType.values()) {
                SKINS.put(type, List.copyOf(mutable.get(type)));
            }
        } catch (Exception e) {
            SexMod.LOGGER.error("Ошибка чтения skins_extra.json", e);
        }
    }

    private static final List<ResourceLocation> ALL_TEXTURES;

    private GirlSkins() {}

    public static List<ResourceLocation> allTextures() {
        return ALL_TEXTURES;
    }

    private static SkinVariant stock(GirlType type) {
        return new SkinVariant("", "Обычная", type.model, type.nudeModel, type.texture, type.handTexture);
    }

    private static SkinVariant custom(
            GirlType type,
            String id,
            String name,
            boolean hasModel,
            boolean hasNude,
            boolean hasHand
    ) {
        String base = "skins/" + type.id + "/" + id + "/";
        String geoBase = "geo/skins/" + type.id + "/" + id + "/";
        ResourceLocation model = hasModel ? loc(geoBase + "dressed.geo.json") : type.model;
        ResourceLocation nude = hasNude ? loc(geoBase + "nude.geo.json") : type.nudeModel;
        ResourceLocation texture = loc(base + "texture.png");
        ResourceLocation hand = hasHand ? loc(base + "hand.png") : type.handTexture;
        return new SkinVariant(id, name, model, nude, texture, hand);
    }

    private static ResourceLocation loc(String path) {
        return ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, path);
    }

    public static List<SkinVariant> forType(GirlType type) {
        return SKINS.getOrDefault(type, List.of(stock(type)));
    }

    public static @Nullable SkinVariant byIndex(GirlType type, int index) {
        List<SkinVariant> list = forType(type);
        return index >= 0 && index < list.size() ? list.get(index) : null;
    }

    public static int indexOf(GirlType type, @Nullable String skinId) {
        if (skinId == null || skinId.isEmpty()) {
            return 0;
        }
        List<SkinVariant> list = forType(type);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id().equalsIgnoreCase(skinId)) {
                return i;
            }
        }
        return 0;
    }

    public static SkinVariant resolve(GirlType type, @Nullable String skinId) {
        List<SkinVariant> list = forType(type);
        if (skinId != null && !skinId.isEmpty()) {
            for (SkinVariant variant : list) {
                if (variant.id().equalsIgnoreCase(skinId)) {
                    return variant;
                }
            }
        }
        return list.getFirst();
    }

    public static String normalize(GirlType type, @Nullable String skinId) {
        return resolve(type, skinId).id();
    }

    public static Set<String> geoBones(SkinVariant skin) {
        String key = skin.model().getPath() + "|" + (skin.nudeModel() != null ? skin.nudeModel().getPath() : "");
        return GEO_BONES_CACHE.computeIfAbsent(key, ignored -> {
            Set<String> bones = new HashSet<>();
            readGeoBones(skin.model().getPath(), bones);
            if (skin.nudeModel() != null) {
                readGeoBones(skin.nudeModel().getPath(), bones);
            }
            return Set.copyOf(bones);
        });
    }

    private static void readGeoBones(String path, Set<String> out) {
        try (InputStream stream = GirlSkins.class.getResourceAsStream("/assets/" + SexMod.MOD_ID + "/" + path)) {
            if (stream == null) {
                return;
            }
            JsonObject root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            if (!root.has("minecraft:geometry") || !root.get("minecraft:geometry").isJsonArray()) {
                return;
            }
            for (JsonElement geomEl : root.getAsJsonArray("minecraft:geometry")) {
                if (!geomEl.isJsonObject()) {
                    continue;
                }
                JsonObject geom = geomEl.getAsJsonObject();
                if (!geom.has("bones") || !geom.get("bones").isJsonArray()) {
                    continue;
                }
                for (JsonElement boneEl : geom.getAsJsonArray("bones")) {
                    if (boneEl.isJsonObject() && boneEl.getAsJsonObject().has("name")) {
                        out.add(boneEl.getAsJsonObject().get("name").getAsString().toLowerCase(Locale.ROOT));
                    }
                }
            }
        } catch (Exception ignored) {}
    }
}
