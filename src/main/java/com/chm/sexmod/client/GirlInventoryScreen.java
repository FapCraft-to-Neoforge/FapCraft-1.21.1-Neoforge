package com.chm.sexmod.client;

import com.chm.sexmod.GirlType;
import com.chm.sexmod.entity.GirlEntity;
import com.chm.sexmod.inventory.GirlInventoryMenu;
import com.chm.sexmod.network.ModPayloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;

/** Экран экипировки (броня, оружие/инструмент, щит, 8 слотов) и быстрых команд компаньона. */
public final class GirlInventoryScreen extends AbstractContainerScreen<GirlInventoryMenu> {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final int[] ARMOR_TOGGLE_CMDS = {
            ModPayloads.CMD_TOGGLE_ARMOR_HEAD,
            ModPayloads.CMD_TOGGLE_ARMOR_CHEST,
            ModPayloads.CMD_TOGGLE_ARMOR_LEGS,
            ModPayloads.CMD_TOGGLE_ARMOR_FEET
    };
    private static final int TOGGLE_SIZE = 8;

    private final @Nullable GirlEntity girl;
    private Button followBtn;
    private Button goHomeBtn;
    private Button guardBtn;

    public GirlInventoryScreen(GirlInventoryMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.girl = menu.getGirl();
        this.imageWidth = 176;
        this.imageHeight = 184;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 90;
    }

    @Override
    protected void init() {
        super.init();
        if (this.girl == null) {
            return;
        }
        int sideX = this.leftPos - 108;
        boolean useRight = sideX < 6;
        if (useRight) {
            sideX = this.leftPos + this.imageWidth + 6;
        }
        int y = this.topPos + 10;
        int w = 102;
        this.followBtn = this.addRenderableWidget(Button.builder(followLabel(), b -> {
            ModPayloads.sendCompanionCommand(this.girl.getId(), ModPayloads.CMD_TOGGLE_FOLLOW);
            this.girl.setFollowing(!this.girl.isFollowing());
            b.setMessage(followLabel());
        }).bounds(sideX, y, w, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Задать дом"), b -> {
            ModPayloads.sendCompanionCommand(this.girl.getId(), ModPayloads.CMD_SET_HOME);
            this.girl.setHomePos(this.girl.blockPosition());
            if (this.goHomeBtn != null) {
                this.goHomeBtn.active = true;
            }
        }).bounds(sideX, y + 24, w, 20).build());

        this.goHomeBtn = this.addRenderableWidget(Button.builder(Component.literal("Идти домой"), b -> {
            ModPayloads.sendCompanionCommand(this.girl.getId(), ModPayloads.CMD_GO_HOME);
            this.girl.setGoingHome(true);
            this.followBtn.setMessage(followLabel());
        }).bounds(sideX, y + 48, w, 20).build());
        this.goHomeBtn.active = this.girl.getHomePos().isPresent();

        this.guardBtn = this.addRenderableWidget(Button.builder(guardLabel(), b -> {
            ModPayloads.sendCompanionCommand(this.girl.getId(), ModPayloads.CMD_TOGGLE_GUARD);
            this.girl.setGuarding(!this.girl.isGuarding());
            b.setMessage(guardLabel());
        }).bounds(sideX, y + 72, w, 20).build());
    }

    private Component followLabel() {
        boolean on = this.girl != null && this.girl.isFollowing();
        return Component.literal(on ? "Следовать: ВКЛ" : "Следовать: ВЫКЛ");
    }

    private Component guardLabel() {
        boolean on = this.girl != null && this.girl.isGuarding();
        return Component.literal(on ? "Охрана: ВКЛ" : "Охрана: ВЫКЛ");
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xEE181022);
        graphics.renderOutline(x, y, this.imageWidth, this.imageHeight, 0xCCFF69B4);

        for (Slot slot : this.menu.slots) {
            int sx = x + slot.x;
            int sy = y + slot.y;
            graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF2B1C38);
            graphics.fill(sx, sy, sx + 16, sy + 16, 0xFF120C18);
            graphics.renderOutline(sx - 1, sy - 1, 18, 18, 0x999060B8);
        }

        // Окно 3D-превью спутницы в надетой броне и с оружием
        int px = x + 28;
        int py = y + 18;
        int pw = 50;
        int ph = 70;
        graphics.fill(px, py, px + pw, py + ph, 0xB00D0814);
        graphics.renderOutline(px, py, pw, ph, 0xAAFF69B4);

        if (this.girl != null) {
            int scale = (this.girl.girlType() == GirlType.GOBLIN || this.girl.girlType() == GirlType.KOBOLD) ? 34 : 28;
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                    graphics, px, py + 2, px + pw, py + ph - 2,
                    scale, 0.0625F, mouseX, mouseY, this.girl);
        }

        graphics.drawString(this.font, "Руки", x + 84, y + 6, 0xFFFFB6E6, false);
        graphics.drawString(this.font, "Рюкзак", x + 84, y + 35, 0xFFD0C0E0, false);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFFFFFFF, false);
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFFB8A8C8, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        Component toggleTooltip = this.renderArmorVisibilityToggles(graphics, mouseX, mouseY);
        if (toggleTooltip != null) {
            graphics.renderTooltip(this.font, toggleTooltip, mouseX, mouseY);
        } else {
            this.renderTooltip(graphics, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && this.girl != null) {
            for (int i = 0; i < GirlInventoryMenu.ARMOR_COUNT; i++) {
                if (!this.hasArmorInSlot(i)) {
                    continue;
                }
                int bx = this.armorToggleX(i);
                int by = this.armorToggleY(i);
                if (mouseX >= bx && mouseX < bx + TOGGLE_SIZE && mouseY >= by && mouseY < by + TOGGLE_SIZE) {
                    ModPayloads.sendCompanionCommand(this.girl.getId(), ARMOR_TOGGLE_CMDS[i]);
                    this.girl.toggleArmorSlotHidden(ARMOR_SLOTS[i]);
                    Minecraft.getInstance().getSoundManager().play(
                            SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private @Nullable Component renderArmorVisibilityToggles(GuiGraphics graphics, int mouseX, int mouseY) {
        if (this.girl == null) {
            return null;
        }
        Component hoveredTooltip = null;
        for (int i = 0; i < GirlInventoryMenu.ARMOR_COUNT; i++) {
            if (!this.hasArmorInSlot(i)) {
                continue;
            }
            int bx = this.armorToggleX(i);
            int by = this.armorToggleY(i);
            boolean hidden = this.girl.isArmorSlotHidden(ARMOR_SLOTS[i]);
            boolean hovered = mouseX >= bx && mouseX < bx + TOGGLE_SIZE && mouseY >= by && mouseY < by + TOGGLE_SIZE;

            int bg = hidden ? 0xDD3B1520 : 0xDD143328;
            int border = hovered ? 0xFFFFFFFF : (hidden ? 0xFFFF6B8B : 0xFF5CE6B0);
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 300.0F);
            graphics.fill(bx, by, bx + TOGGLE_SIZE, by + TOGGLE_SIZE, bg);
            graphics.renderOutline(bx, by, TOGGLE_SIZE, TOGGLE_SIZE, border);
            if (hidden) {
                // Перечёркнутый значок (скрыто)
                graphics.fill(bx + 2, by + 3, bx + 6, by + 5, 0xFFFF88A0);
            } else {
                // Зрачок/индикатор (видно)
                graphics.fill(bx + 2, by + 2, bx + 6, by + 6, 0xFF88FFD0);
                graphics.fill(bx + 3, by + 3, bx + 5, by + 5, 0xFFFFFFFF);
            }
            graphics.pose().popPose();

            if (hovered) {
                hoveredTooltip = Component.literal(hidden ? "Показать броню" : "Скрыть броню");
            }
        }
        return hoveredTooltip;
    }

    private boolean hasArmorInSlot(int index) {
        return index >= 0 && index < this.menu.slots.size() && !this.menu.getSlot(index).getItem().isEmpty();
    }

    private int armorToggleX(int index) {
        Slot slot = this.menu.getSlot(index);
        return this.leftPos + slot.x + 17 - TOGGLE_SIZE;
    }

    private int armorToggleY(int index) {
        Slot slot = this.menu.getSlot(index);
        return this.topPos + slot.y - 1;
    }
}
