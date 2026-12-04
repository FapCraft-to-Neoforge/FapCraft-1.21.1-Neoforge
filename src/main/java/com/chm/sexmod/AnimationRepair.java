package com.chm.sexmod;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * GeckoLib 3 проглатывал кривые значения экспорта Blockbench. GeckoLib 4 из-за них
 * роняет клип или крутит кости не туда. Чинилка применяется только к ветке bones,
 * чтобы не портить sound_effects, particle_effects и метаданные клипа.
 */
public final class AnimationRepair {
    private static final Pattern NUMBER_KEY = Pattern.compile("-?\\d+(?:\\.\\d+)?");
    private static final Pattern BARE_WORD = Pattern.compile("\\s*[A-Za-z_]+\\s*");
    private static final Pattern EASE_AFTER = Pattern.compile("(?i)\\s*[+\\-]\\s*ease[a-z]+\\b");
    private static final Pattern EASE_BEFORE = Pattern.compile("(?i)\\bease[a-z]+\\s*[+\\-]\\s*");
    private static final Pattern PITCH_YAW = Pattern.compile("(?i)\\s*[+\\-]\\s*(pitch|yaw)\\b");
    private static final Pattern LINEAR_PAREN = Pattern.compile("(?i)\\s*[+\\-]?\\s*\\(linear\\)");
    private static final Pattern KOBOLD_SIZE = Pattern.compile("(?i)\\b(size|scale)\\b");
    private static final Pattern DANGLING_OP = Pattern.compile("\\s*[-+*/]\\s*\\.?\\s*$");
    private static final Pattern PURE_MATH = Pattern.compile("^[0-9.+\\-*/()\\s,]+$");

    private AnimationRepair() {}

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
            if (!root.has("animations") || !root.get("animations").isJsonObject()) {
                return json;
            }
            JsonObject animations = root.getAsJsonObject("animations");
            for (Map.Entry<String, JsonElement> entry : animations.entrySet()) {
                if (!entry.getValue().isJsonObject()) {
                    continue;
                }
                JsonObject clip = entry.getValue().getAsJsonObject();
                if (clip.has("bones") && clip.get("bones").isJsonObject()) {
                    clip.add("bones", fix(clip.get("bones")));
                }
            }
            return root.toString();
        } catch (RuntimeException exception) {
            SexMod.LOGGER.warn("Не удалось починить файл анимации, оставляю как есть: {}", exception.toString());
            return json;
        }
    }

    private static JsonElement fix(JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return element;
        }
        if (element.isJsonArray()) {
            JsonArray array = new JsonArray();
            for (JsonElement child : element.getAsJsonArray()) {
                array.add(fix(child));
            }
            return array;
        }
        if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isString()) {
                return fixString(primitive.getAsString());
            }
            return element;
        }
        if (!element.isJsonObject()) {
            return element;
        }
        JsonObject object = element.getAsJsonObject();
        List<String> keys = new ArrayList<>(object.keySet());
        boolean timeline = !keys.isEmpty() && keys.stream().allMatch(key -> NUMBER_KEY.matcher(key).matches());
        if (timeline) {
            keys.sort(Comparator.comparingDouble(Double::parseDouble));
        }
        JsonObject out = new JsonObject();
        for (String key : keys) {
            JsonElement fixed = "easing".equals(key) ? object.get(key) : fix(object.get(key));
            if (timeline && fixed.isJsonArray()) {
                JsonObject wrapped = new JsonObject();
                wrapped.add("vector", fixed);
                fixed = wrapped;
            }
            out.add(key, fixed);
        }
        if (timeline && Double.parseDouble(keys.get(0)) > 0.0D) {
            JsonElement first = out.get(keys.get(0));
            JsonElement vector = first;
            if (first.isJsonObject()) {
                JsonObject frame = first.getAsJsonObject();
                if (frame.has("pre")) {
                    vector = frame.get("pre");
                } else if (frame.has("vector")) {
                    vector = frame.get("vector");
                } else if (frame.has("post")) {
                    vector = frame.get("post");
                }
                if (vector.isJsonObject() && vector.getAsJsonObject().has("vector")) {
                    vector = vector.getAsJsonObject().get("vector");
                }
            }
            JsonObject heldFrame = new JsonObject();
            heldFrame.add("vector", vector);
            JsonObject held = new JsonObject();
            held.add("0.0", heldFrame);
            for (Map.Entry<String, JsonElement> entry : out.entrySet()) {
                held.add(entry.getKey(), entry.getValue());
            }
            return held;
        }
        return out;
    }

    private static JsonElement fixString(String raw) {
        String value = raw.replace("`", "");
        if (BARE_WORD.matcher(value).matches() && !value.toLowerCase().contains("query") && !value.toLowerCase().contains("math")) {
            return new JsonPrimitive(0);
        }
        value = EASE_AFTER.matcher(value).replaceAll("");
        value = EASE_BEFORE.matcher(value).replaceAll("");
        value = PITCH_YAW.matcher(value).replaceAll("");
        value = LINEAR_PAREN.matcher(value).replaceAll("");
        value = KOBOLD_SIZE.matcher(value).replaceAll("0.15");
        value = value.replace("NaN", "0");
        value = DANGLING_OP.matcher(value).replaceAll("").trim();
        if (value.isEmpty() || value.chars().noneMatch(Character::isLetterOrDigit)) {
            return new JsonPrimitive(0);
        }
        String lower = value.toLowerCase();
        if (!lower.contains("query") && (PURE_MATH.matcher(value).matches() || lower.contains("math."))) {
            try {
                double evaluated = new ExprParser(value).parse();
                if (Double.isFinite(evaluated)) {
                    if (Math.abs(evaluated - Math.rint(evaluated)) < 1.0E-9D) {
                        return new JsonPrimitive((long) Math.rint(evaluated));
                    }
                    return new JsonPrimitive(evaluated);
                }
            } catch (RuntimeException ignored) {}
        }
        return new JsonPrimitive(value);
    }

    private static final class ExprParser {
        private final String s;
        private int pos;

        ExprParser(String s) {
            this.s = s;
        }

        double parse() {
            double v = parseAddSub();
            skipWs();
            if (pos != s.length()) {
                throw new IllegalArgumentException("Unexpected char");
            }
            return v;
        }

        private double parseAddSub() {
            double v = parseMulDiv();
            while (true) {
                skipWs();
                if (eat('+')) {
                    v += parseMulDiv();
                } else if (eat('-')) {
                    v -= parseMulDiv();
                } else {
                    return v;
                }
            }
        }

        private double parseMulDiv() {
            double v = parseUnary();
            while (true) {
                skipWs();
                if (eat('*')) {
                    v *= parseUnary();
                } else if (eat('/')) {
                    double d = parseUnary();
                    v = d == 0.0D ? 0.0D : v / d;
                } else {
                    return v;
                }
            }
        }

        private double parseUnary() {
            skipWs();
            if (eat('+')) {
                return parseUnary();
            }
            if (eat('-')) {
                return -parseUnary();
            }
            if (eat('(')) {
                double v = parseAddSub();
                skipWs();
                if (!eat(')')) {
                    throw new IllegalArgumentException("Missing )");
                }
                return v;
            }
            if (s.regionMatches(true, pos, "math.", 0, 5)) {
                pos += 5;
                int fnStart = pos;
                while (pos < s.length() && Character.isLetter(s.charAt(pos))) {
                    pos++;
                }
                String fn = s.substring(fnStart, pos).toLowerCase();
                skipWs();
                if (!eat('(')) {
                    throw new IllegalArgumentException("Missing (");
                }
                double a = parseAddSub();
                skipWs();
                double b = 0.0D;
                if (eat(',')) {
                    b = parseAddSub();
                    skipWs();
                }
                if (!eat(')')) {
                    throw new IllegalArgumentException("Missing )");
                }
                return switch (fn) {
                    case "pow" -> Math.pow(a, b);
                    case "abs" -> Math.abs(a);
                    case "sqrt" -> Math.sqrt(Math.max(0.0D, a));
                    case "sin" -> Math.sin(Math.toRadians(a));
                    case "cos" -> Math.cos(Math.toRadians(a));
                    case "min" -> Math.min(a, b);
                    case "max" -> Math.max(a, b);
                    default -> throw new IllegalArgumentException("Unknown math fn: " + fn);
                };
            }
            int start = pos;
            while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
                pos++;
            }
            if (start == pos) {
                throw new IllegalArgumentException("Missing number");
            }
            return Double.parseDouble(s.substring(start, pos));
        }

        private void skipWs() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) {
                pos++;
            }
        }

        private boolean eat(char c) {
            if (pos < s.length() && s.charAt(pos) == c) {
                pos++;
                return true;
            }
            return false;
        }
    }
}
