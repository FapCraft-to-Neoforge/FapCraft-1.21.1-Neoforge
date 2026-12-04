package com.chm.sexmod.client;

import com.chm.sexmod.GirlType;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Фейковый чат NPC слева сверху (чуть ниже счётчика кадров), на русском языке.
 * Не засоряет основной игровой чат Minecraft.
 */
public final class NpcChatOverlay {
    private static final long FADE_START_MS = 4500L;
    private static final long MAX_AGE_MS = 5800L;
    private static final int MAX_LINES = 5;

    private record Entry(String speaker, String text, long createdAt) {}

    private static final List<Entry> ENTRIES = new ArrayList<>();

    private NpcChatOverlay() {}

    public static void push(String speaker, String text) {
        if (text == null || text.isBlank()) {
            return;
        }
        long now = System.currentTimeMillis();
        for (Entry existing : ENTRIES) {
            if (existing.speaker().equals(speaker) && existing.text().equals(text) && now - existing.createdAt() < 3500L) {
                return;
            }
        }
        ENTRIES.add(new Entry(speaker, text, now));
        while (ENTRIES.size() > MAX_LINES) {
            ENTRIES.removeFirst();
        }
    }

    public static void pushCue(GirlType type, String cue) {
        String text = translateCue(type, cue);
        if (text != null) {
            push(type.russianName, text);
        }
    }

    public static void clear() {
        ENTRIES.clear();
    }

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || ENTRIES.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        Iterator<Entry> it = ENTRIES.iterator();
        while (it.hasNext()) {
            if (now - it.next().createdAt > MAX_AGE_MS) {
                it.remove();
            }
        }
        if (ENTRIES.isEmpty()) {
            return;
        }

        RenderSystem.enableBlend();
        int x = 8;
        int y = 26;
        int lineH = 12;
        for (Entry entry : ENTRIES) {
            long age = now - entry.createdAt;
            float alpha = age <= FADE_START_MS ? 1.0F : Math.max(0.0F, 1.0F - (float) (age - FADE_START_MS) / (MAX_AGE_MS - FADE_START_MS));
            int a = (int) (alpha * 255.0F);
            if (a < 8) {
                continue;
            }
            String prefix = "<" + entry.speaker + "> ";
            String full = prefix + entry.text;
            int width = mc.font.width(full);
            int bgAlpha = (int) (alpha * 145.0F);
            graphics.fill(x - 3, y - 2, x + width + 4, y + 10, (bgAlpha << 24));
            int prefixColor = (a << 24) | 0xFF7EC8;
            int textColor = (a << 24) | 0xF2F2F2;
            graphics.drawString(mc.font, prefix, x, y, prefixColor, true);
            graphics.drawString(mc.font, entry.text, x + mc.font.width(prefix), y, textColor, true);
            y += lineH;
        }
        RenderSystem.disableBlend();
    }

    private static String translateCue(GirlType type, String cue) {
        if (cue == null || cue.isEmpty()) {
            return null;
        }
        return switch (cue) {
            case "stripMSG1" -> "Хихи~";
            case "paymentMSG1" -> "А?~";
            case "paymentMSG3" -> "Хехе~";
            case "bjiMSG1" -> "Что ты делаешь?..";
            case "bjiMSG2" -> "Эх... мальчишки...";
            case "bjiMSG3" -> "О-ого!..";
            case "bjiMSG5" -> "Хмф~";
            case "bjiMSG6" -> "Нравится?~";
            case "bjiMSG7" -> "Хихихи~";
            case "bjiMSG9" -> "Давай ближе~";
            case "bjcMSG1", "bjcMSG2" -> "Ммф~...";
            case "bjcMSG3" -> "Ах... вот это да~";
            case "doggyGoOnBedMSG1" -> "Чего ждёшь?~";
            case "doggyGoOnBedMSG2" -> "Иди ко мне~";
            case "doggyGoOnBedMSG3" -> "Хихи~";
            case "hugMSG2", "hugselectedMSG1" -> "Иди сюда~";
            case "hugMSG4" -> "Тепло с тобой~";
            case "headpatMSG1", "headpatMSG2" -> "Мур~";
            case "headpatMSG4" -> "Ещё погладь~";
            case "sitdownMSG1" -> type == GirlType.ELLIE ? "Иди к мамочке~" : "Присаживайся~";
            case "cowgirlStartMSG0" -> "Держись крепче~";
            case "cowgirlcumMSG5", "missionary_cumMSG2" -> "Умница, хороший мальчик~";
            case "summonMSG1" -> "Хаяя! Попался, смертный~";
            case "summonMSG2" -> "У тебя есть три желания!";
            case "summonMSG3" -> "Ну давай, не стесняйся~";
            case "summonMSG4" -> "Могу наколдовать богатство...";
            case "summonMSG5" -> "...или исполнить другое желание~";
            case "summonMSG6" -> "Решай быстрее, хозяин~";
            case "summonMSG8" -> "Загадывай желание~";
            case "summon_normalMSG1" -> "Снова зовёшь меня?~";
            case "summon_normalMSG2" -> "У тебя осталось ещё немного желаний~";
            case "summon_normalMSG3" -> "Выбирай с умом~";
            case "summon_normalMSG4" -> "Чем порадовать господина?~";
            case "summon_normalMSG5" -> "Я вся во внимании~";
            case "summon_sandMSG1" -> "Кха!.. Песок повсюду!";
            case "summon_sandMSG2" -> "Выбери место получше!";
            case "rich_MSG1" -> "Исполнено — лови сокровища~";
            case "sitting_introMSG1" -> "Ня~ Присаживайся!";
            case "touch_boobsMSG1" -> "Осторожнее лапками~";
            case "dialog1" -> "Не торопись, смертный~";
            case "dialog5" -> "Вот так лучше~";
            default -> null;
        };
    }
}
