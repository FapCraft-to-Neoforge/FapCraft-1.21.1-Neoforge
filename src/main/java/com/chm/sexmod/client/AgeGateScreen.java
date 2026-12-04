package com.chm.sexmod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Предупреждение 18+. «Мне нет 18» закрывает игру и ничего не удаляет. */
public final class AgeGateScreen extends Screen {
    private static final Path CONFIRMED = FMLPaths.CONFIGDIR.get().resolve("sexmod-age-confirmed");
    private final Screen parent;

    public AgeGateScreen(Screen parent) {
        super(Component.translatable("gui.sexmod.age.title"));
        this.parent = parent;
    }

    public static boolean isConfirmed() {
        return Files.exists(CONFIRMED);
    }

    @Override
    protected void init() {
        int y = this.height / 2 + 24;
        this.addRenderableWidget(Button.builder(Component.translatable("gui.sexmod.age.yes"), button -> {
            try {
                Files.writeString(CONFIRMED, "confirmed\n");
            } catch (IOException ignored) {
                // Без файла предупреждение покажется снова.
            }
            if (this.minecraft != null) {
                this.minecraft.setScreen(this.parent);
            }
        }).bounds(this.width / 2 - 155, y, 150, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.sexmod.age.no"), button -> {
            if (this.minecraft != null) {
                this.minecraft.stop();
            }
        }).bounds(this.width / 2 + 5, y, 150, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 40, 0xFF5555);
        graphics.drawCenteredString(this.font, Component.translatable("gui.sexmod.age.text"), this.width / 2, this.height / 2 - 16, 0xFFFFFF);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
