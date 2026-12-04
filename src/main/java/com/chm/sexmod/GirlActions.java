package com.chm.sexmod;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Цепочки оригинальных и вшитых кастомных клипов. Кнопка не показывается, если клипа нет. */
public final class GirlActions {
    public static final String STRIP = "strip";
    public static final String DRESS = "dress";

    public record Action(
            String id,
            @Nullable Item cost,
            int count,
            boolean partner,
            boolean stripFirst,
            boolean casual,
            List<String> stages,
            @Nullable String customLabel
    ) {
        public Action(String id, @Nullable Item cost, int count, boolean partner, boolean stripFirst, boolean casual, List<String> stages) {
            this(id, cost, count, partner, stripFirst, casual, stages, null);
        }

        public String translationKey() {
            return "action.sexmod." + this.id;
        }

        public Component displayComponent() {
            return this.customLabel != null && !this.customLabel.isEmpty()
                    ? Component.literal(this.customLabel)
                    : Component.translatable(this.translationKey());
        }
    }

    private static final Map<GirlType, List<Action>> ACTIONS = new EnumMap<>(GirlType.class);
    private static final Map<GirlType, List<Action>> RESOLVED_CACHE = new EnumMap<>(GirlType.class);

    static {
        add(GirlType.JENNY, scene("blowjob", Items.EMERALD, 3, true, "blowjobintro", "blowjobsuck", "blowjobthrust", "blowjobcum"));
        add(GirlType.JENNY, scene("blowjob_alt", Items.EMERALD, 3, true, "bj2_intro", "bj2_suck", "bj2_thrust", "bj2_cum"));
        add(GirlType.JENNY, scene("boobjob", Items.ENDER_PEARL, 2, true, "paizuri_start", "paizuri_slow", "paizuri_fast", "paizuri_cum"));
        add(GirlType.JENNY, scene("doggy", Items.DIAMOND, 2, true, "doggystart", "doggyslow", "doggyfast_soft", "doggyfast_hard", "doggycum"));
        add(GirlType.JENNY, scene("missionary_alt", Items.DIAMOND, 2, true, "miss2_start", "miss2_slow", "miss2_fast", "miss2_cum"));
        add(GirlType.JENNY, scene("missionary", Items.DIAMOND, 2, true, "miss_start", "miss_slow", "miss_fast", "miss_cum"));
        add(GirlType.JENNY, solo("wave", "wave"));

        add(GirlType.ELLIE, scene("missionary", null, 0, true, "missionary_start", "missionary_slow", "missionary_fast", "missionary_cum"));
        add(GirlType.ELLIE, scene("missionary_squat", null, 0, true, "squat_start", "squat_slow", "squat_fast", "squat_cum"));
        add(GirlType.ELLIE, scene("cowgirl", null, 0, true, "cowgirlstart", "cowgirlslow2", "cowgirlfast", "cowgirlcum"));
        add(GirlType.ELLIE, scene("reverse_cowgirl", null, 0, true, "revcow_start", "revcow_slow", "revcow_fast", "revcow_cum"));
        add(GirlType.ELLIE, scene("carry", null, 0, true, "carry_intro", "carry_slow1", "carry_slow2", "carry_fast", "carry_cum"));
        add(GirlType.ELLIE, scene("hug", null, 0, false, "hug"));

        add(GirlType.BIA, scene("anal", null, 0, true, "anal_prepare", "anal_start", "anal_slow", "anal_fast", "anal_cum"));
        add(GirlType.BIA, scene("vaginal_close", null, 0, true, "vaginal_close_prepare", "vaginal_close_start", "vaginal_close_slow", "vaginal_close_fast", "vaginal_close_cum"));
        add(GirlType.BIA, scene("prone_doggy", null, 0, true, "prone_doggy_intro", "prone_doggy_insert", "prone_doggy_soft", "prone_doggy_hard1", "prone_doggy_cum"));
        add(GirlType.BIA, scene("missionary_bed", null, 0, true, "miss_bed_intro", "miss_bed_insert", "miss_bed_soft", "miss_bed_hard", "miss_bed_cum"));
        add(GirlType.BIA, scene("cowgirl", null, 0, true, "cowgirl_intro", "cowgirl_insert", "cowgirl_soft", "cowgirl_hard1", "cowgirl_cum"));
        add(GirlType.BIA, scene("headpat", null, 0, false, "headpat"));
        add(GirlType.BIA, solo("wave", "wave"));

        add(GirlType.BEE, scene("sex", null, 0, false, "sex_start", "sex_slow", "sex_fast", "sex_cum"));
        add(GirlType.BEE, scene("anal", null, 0, false, "anal_start", "anal_slow", "anal_fast", "anal_cum"));

        add(GirlType.LUNA, scene("sex", Items.COD, 3, false, "sitting_intro", "sitting_slow", "sitting_fast", "sitting_cum"));
        add(GirlType.LUNA, scene("missionary", Items.COD, 3, false, "miss_intro", "miss_slow", "miss_fast", "miss_cum"));
        add(GirlType.LUNA, scene("touch_boobs", Items.SALMON, 2, false, "touch_boobs_intro", "touch_boobs_slow", "touch_boobs_fast", "touch_boobs_cum"));
        add(GirlType.LUNA, solo("headpat", "head_pat"));

        add(GirlType.ALLIE, scene("deepthroat", null, 0, false, "deepthroat_prepare", "deepthroat_start", "deepthroat_slow", "deepthroat_fast", "deepthroat_cum"));
        add(GirlType.ALLIE, scene("reverse_cowgirl", null, 0, false, "reverse_cowgirl_start", "reverse_cowgirl_slow1", "reverse_cowgirl_fasts", "reverse_cowgirl_cum"));
        add(GirlType.ALLIE, scene("anal", null, 0, false, "anal_alt_start", "anal_alt_slow1", "anal_alt_fasts", "anal_alt_cum"));
        add(GirlType.ALLIE, solo("rich", "rich"));

        add(GirlType.SLIME, scene("doggy", null, 0, true, "doggystart", "doggyslow", "doggyfast", "doggycum"));
        add(GirlType.SLIME, scene("blowjob", null, 0, true, "blowjobsuck", "blowjobthrust", "blowjobcum"));

        add(GirlType.GALATH, scene("bed", null, 0, false, "bed_slow", "bed_fast", "bed_cum"));
        add(GirlType.GALATH, scene("corrupt", null, 0, false, "corrupt_intro", "corrupt_slow", "corrupt_hard", "corrupt_cum"));
        add(GirlType.GALATH, scene("licking", null, 0, false, "pussy_licking"));
        add(GirlType.GALATH, solo("masturbate", "masterbating_sitting", "masterbating_sitting_cum"));

        add(GirlType.MANGLELIE, scene("double", null, 0, false, "double_holding_slow", "double_holding_hard", "double_holding_cum"));

        add(GirlType.KOBOLD, scene("blowjob", null, 0, false, "blowjobStart", "blowjobSlowL", "blowjobFast", "blowjobCum"));
        add(GirlType.KOBOLD, scene("anal", null, 0, false, "analStart", "analSoft", "analHard", "analCum"));
        add(GirlType.KOBOLD, scene("mating", null, 0, false, "mating_press_start", "mating_press_soft", "mating_press_hard", "mating_press_cum"));

        add(GirlType.GOBLIN, scene("nelson", null, 0, false, "nelson_intro", "nelson_slow", "nelson_fasts", "nelson_cum"));
        add(GirlType.GOBLIN, scene("breeding", null, 0, false, "breeding_intro_1", "breeding_slow_1l", "breeding_fast_1s", "breeding_cum_1"));
        add(GirlType.GOBLIN, scene("paizuri", null, 0, false, "paizuri_start", "paizuri_slow", "paizuri_fast", "paizuri_cum"));
        loadExtraActions();
    }

    private GirlActions() {}

    private static void loadExtraActions() {
        try (InputStream stream = GirlActions.class.getResourceAsStream("/assets/sexmod/actions_extra.json")) {
            if (stream == null) {
                return;
            }
            JsonElement root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
            if (!root.isJsonArray()) {
                return;
            }
            for (JsonElement el : root.getAsJsonArray()) {
                if (!el.isJsonObject()) {
                    continue;
                }
                JsonObject obj = el.getAsJsonObject();
                GirlType type = GirlType.byId(obj.has("type") ? obj.get("type").getAsString() : "");
                if (type == null || !obj.has("id") || !obj.has("stages")) {
                    continue;
                }
                String id = obj.get("id").getAsString();
                String label = obj.has("label") && !obj.get("label").isJsonNull() ? obj.get("label").getAsString() : id;
                boolean partner = obj.has("partner") && obj.get("partner").getAsBoolean();
                List<String> stages = new ArrayList<>();
                for (JsonElement s : obj.getAsJsonArray("stages")) {
                    stages.add(s.getAsString());
                }
                if (!stages.isEmpty()) {
                    // Все доп. анимации помещаем в пагинируемый список сцен (casual=false), чтобы не вылезать за экран.
                    add(type, new Action(id, null, 0, partner, false, false, List.copyOf(stages), label));
                }
            }
        } catch (Exception e) {
            SexMod.LOGGER.error("Ошибка чтения actions_extra.json", e);
        }
    }

    private static Action scene(String id, @Nullable Item cost, int count, boolean stripFirst, String... stages) {
        return new Action(id, cost, count, true, stripFirst, false, List.of(stages), null);
    }

    private static Action solo(String id, String... stages) {
        return new Action(id, null, 0, false, false, true, List.of(stages), null);
    }

    private static void add(GirlType type, Action action) {
        ACTIONS.computeIfAbsent(type, ignored -> new ArrayList<>()).add(action);
    }

    public static List<Action> forType(GirlType type) {
        return RESOLVED_CACHE.computeIfAbsent(type, t -> {
            AnimationIndex index = AnimationIndex.get(t);
            List<Action> result = new ArrayList<>();
            for (Action action : ACTIONS.getOrDefault(t, List.of())) {
                List<String> stages = action.stages().stream().filter(index::has).toList();
                if (!stages.isEmpty()) {
                    result.add(new Action(action.id(), action.cost(), action.count(), action.partner(), action.stripFirst(), action.casual(), List.copyOf(stages), action.customLabel()));
                }
            }
            return List.copyOf(result);
        });
    }

    public static @Nullable Action byIndex(GirlType type, int index) {
        List<Action> list = forType(type);
        return index >= 0 && index < list.size() ? list.get(index) : null;
    }

    public static int indexOf(GirlType type, String id) {
        List<Action> list = forType(type);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }

    public static @Nullable Action find(GirlType type, String id) {
        for (Action action : forType(type)) {
            if (action.id().equals(id)) {
                return action;
            }
        }
        return null;
    }
}
