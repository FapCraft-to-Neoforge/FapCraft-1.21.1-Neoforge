package com.chm.sexmod;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Дополняет .geo.json: добавляет недостающий pivot центра для повернутых кубов (актуально для сторонних паков)
 * и кость boyCam к моделям с Head2, если её не было в оригинальном geo.
 * Нативные повороты кубов GeckoLib 4.9.3 (RenderUtil.rotateMatrixAroundCube) выполняются без создания тысяч лишних _cr-костей.
 */
public final class GeoRepair {
    private GeoRepair() {}

    public static String repair(String json) {
        if (json == null || json.isBlank()) {
            return json;
        }
        try {
            JsonElement rootElement = JsonParser.parseString(json);
            if (!rootElement.isJsonObject()) {
                return json;
            }
            JsonObject root = rootElement.getAsJsonObject();
            JsonArray geometries = root.getAsJsonArray("minecraft:geometry");
            if (geometries == null) {
                return json;
            }
            boolean changed = false;
            for (JsonElement geometryElement : geometries) {
                if (!geometryElement.isJsonObject()) {
                    continue;
                }
                JsonObject geometry = geometryElement.getAsJsonObject();
                JsonArray bones = geometry.getAsJsonArray("bones");
                if (bones == null) {
                    continue;
                }
                Set<String> boneNames = new HashSet<>();
                for (JsonElement boneElement : bones) {
                    if (!boneElement.isJsonObject()) {
                        continue;
                    }
                    JsonObject bone = boneElement.getAsJsonObject();
                    if (bone.has("name")) {
                        boneNames.add(bone.get("name").getAsString());
                    }
                    if (!bone.has("cubes") || !bone.get("cubes").isJsonArray()) {
                        continue;
                    }
                    for (JsonElement cubeElement : bone.getAsJsonArray("cubes")) {
                        if (!cubeElement.isJsonObject()) {
                            continue;
                        }
                        JsonObject cube = cubeElement.getAsJsonObject();
                        if (rotated(cube) && !cube.has("pivot") && cube.has("origin") && cube.has("size")) {
                            cube.add("pivot", center(cube));
                            changed = true;
                        }
                    }
                }
                if (boneNames.contains("Head2") && !boneNames.contains("boyCam")) {
                    JsonObject boyCam = new JsonObject();
                    boyCam.addProperty("name", "boyCam");
                    boyCam.addProperty("parent", "Head2");
                    JsonArray pivot = new JsonArray();
                    pivot.add(0);
                    pivot.add(26.25);
                    pivot.add(-19.5);
                    boyCam.add("pivot", pivot);
                    bones.add(boyCam);
                    changed = true;
                }
            }
            return changed ? root.toString() : json;
        } catch (RuntimeException exception) {
            SexMod.LOGGER.warn("Не удалось перенести повороты кубов в кости: {}", exception.toString());
            return json;
        }
    }

    private static boolean rotated(JsonObject cube) {
        if (!cube.has("rotation") || !cube.get("rotation").isJsonArray()) {
            return false;
        }
        for (JsonElement axis : cube.getAsJsonArray("rotation")) {
            if (axis.isJsonPrimitive() && Math.abs(axis.getAsDouble()) > 0.01D) {
                return true;
            }
        }
        return false;
    }

    private static JsonArray center(JsonObject cube) {
        JsonArray origin = cube.getAsJsonArray("origin");
        JsonArray size = cube.getAsJsonArray("size");
        JsonArray pivot = new JsonArray();
        for (int axis = 0; axis < 3; axis++) {
            double start = origin.get(axis).getAsDouble();
            double length = size.get(axis).getAsDouble();
            pivot.add(start + length / 2.0D);
        }
        return pivot;
    }
}
