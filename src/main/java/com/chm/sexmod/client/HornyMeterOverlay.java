package com.chm.sexmod.client;

import com.chm.sexmod.SexMod;
import com.chm.sexmod.entity.GirlEntity;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Оригинальная шкала возбуждения (hornymeter.png) во время сцены:
 * показывает процент, текущий темп (Обычная / Быстрая) и подсказку финала.
 */
public final class HornyMeterOverlay {
    private static final ResourceLocation METER_TEX =
            ResourceLocation.fromNamespaceAndPath(SexMod.MOD_ID, "textures/gui/hornymeter.png");
    private static final int FRAME_W = 146;
    private static final int FRAME_H = 175;

    private static float visualHorny = 0.0F;
    private static float thrustPulse = 0.0F;

    private HornyMeterOverlay() {}

    public static void onThrust() {
        thrustPulse = 0.05F;
    }

    public static void reset() {
        visualHorny = 0.0F;
        thrustPulse = 0.0F;
    }

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || !(mc.player.getVehicle() instanceof GirlEntity girl) || !girl.showsHornyMeter()) {
            reset();
            return;
        }

        float target = girl.getHorny();
        visualHorny = Mth.lerp(0.22F, visualHorny, target);
        if (Math.abs(visualHorny - target) < 0.05F) {
            visualHorny = target;
        }
        thrustPulse *= 0.80F;
        if (thrustPulse < 0.003F) {
            thrustPulse = 0.0F;
        }

        float pct = Mth.clamp(visualHorny / 100.0F, 0.0F, 1.0F);
        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();
        float baseScale = 1.0F;
        float dynamicScale = baseScale * (1.0F + thrustPulse);
        float scaledW = FRAME_W * dynamicScale;
        float scaledH = FRAME_H * dynamicScale;
        float posX = screenWidth - scaledW - 14.0F;
        float posY = screenHeight - scaledH - 28.0F;

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(posX, posY, 0.0F);
        pose.scale(dynamicScale, dynamicScale, 1.0F);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blit(METER_TEX, 0, 0, 0.0F, 0.0F, FRAME_W, FRAME_H, 256, 256);

        float r = 1.0F;
        float g = pct >= 0.85F ? 0.14F : (pct >= 0.5F ? 0.12F : 0.30F);
        float b = pct >= 0.85F ? 0.72F : (pct >= 0.5F ? 0.58F : 0.68F);
        graphics.setColor(r, g, b, 0.94F);

        float ballPct = Math.min(1.0F, visualHorny / 25.0F);
        int ballH = Math.round(31.0F * ballPct);
        if (ballH > 0) {
            int topY = 138 + (31 - ballH);
            float texV = 138.0F + (31 - ballH);
            graphics.blit(METER_TEX, 8, topY, 212.0F, texV, 28, ballH, 256, 256);
            graphics.blit(METER_TEX, 110, topY, 212.0F, texV, 28, ballH, 256, 256);
        }

        int shaftH = Math.round(159.0F * pct);
        if (shaftH > 0) {
            int topY = 8 + (159 - shaftH);
            float texV = 8.0F + (159 - shaftH);
            graphics.blit(METER_TEX, 57, topY, 159.0F, texV, 32, shaftH, 256, 256);
        }

        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
        pose.popPose();

        int textX = Math.round(posX + scaledW / 2.0F);
        int textY = Math.round(posY + scaledH + 4.0F);
        boolean isCum = girl.getAnimation().toLowerCase().contains("cum");
        if (isCum) {
            graphics.drawCenteredString(mc.font, Component.literal("★ ФИНАЛ ★"), textX, textY, 0xFFFFD700);
        } else if (visualHorny >= 99.5F) {
            boolean flash = (System.currentTimeMillis() / 220) % 2 == 0;
            graphics.drawCenteredString(mc.font, Component.literal("[Пробел] Финал!"), textX, textY, flash ? 0xFFFFD700 : 0xFFFF4FA3);
            graphics.drawCenteredString(mc.font, Component.literal("[Shift] Выйти"), textX, textY + 11, 0xFFD0D0D0);
        } else {
            int percent = Math.min(100, Math.round(visualHorny));
            String speed = girl.isFastMode() ? "Быстрая" : (girl.isThrusting() ? "Ускорение" : "Обычная");
            graphics.drawCenteredString(mc.font, Component.literal(percent + "% • " + speed), textX, textY, 0xFFFF79B8);
            graphics.drawCenteredString(mc.font, Component.literal("[Пробел] Темп • [I] Скорость"), textX, textY + 11, 0xFFD8D8D8);
        }
    }
}
