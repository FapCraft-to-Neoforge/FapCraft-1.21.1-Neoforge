package com.chm.sexmod.client;

import com.chm.sexmod.GirlSkins;
import com.chm.sexmod.GirlType;
import com.chm.sexmod.entity.GirlEntity;
import com.chm.sexmod.network.ModPayloads;
import com.chm.sexmod.registry.ModAttachments;
import com.chm.sexmod.registry.ModEntities;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Экран выбора облика NPC (сверху) и скина (снизу) с поиском и скроллом колесиком. */
public final class TransformScreen extends Screen {
    public static boolean renderingHumanPreview = false;

    private record SkinChoice(int realIndex, GirlSkins.SkinVariant variant) {}

    private final List<@Nullable GirlType> forms = new ArrayList<>();
    private final Map<GirlType, GirlEntity> previewCache = new EnumMap<>(GirlType.class);
    private final List<SkinChoice> filteredSkins = new ArrayList<>();
    private int formIndex = 0;
    private int skinPos = 0;
    private String searchQuery = "";

    private EditBox searchBox;
    private Button skinPrevButton;
    private Button skinNextButton;

    public TransformScreen() {
        super(Component.translatable("gui.sexmod.transform.title"));
        Minecraft mc = Minecraft.getInstance();
        String currentForm = mc.player != null ? mc.player.getData(ModAttachments.GIRL_FORM) : "";
        String currentSkin = mc.player != null ? mc.player.getData(ModAttachments.GIRL_SKIN) : "";

        this.forms.add(null); // Человек
        int targetSkinRealIdx = 0;
        for (GirlType type : GirlType.values()) {
            this.forms.add(type);
            if (type.id.equalsIgnoreCase(currentForm)) {
                this.formIndex = this.forms.size() - 1;
                targetSkinRealIdx = GirlSkins.indexOf(type, currentSkin);
            }
        }
        this.rebuildSkinFilter(targetSkinRealIdx);
    }

    private @Nullable GirlType selectedForm() {
        return this.forms.get(this.formIndex);
    }

    private void rebuildSkinFilter(int preferRealIndex) {
        this.filteredSkins.clear();
        GirlType form = this.selectedForm();
        if (form == null) {
            this.skinPos = 0;
            return;
        }
        List<GirlSkins.SkinVariant> all = GirlSkins.forType(form);
        String q = this.searchQuery.trim().toLowerCase(Locale.ROOT);
        for (int i = 0; i < all.size(); i++) {
            GirlSkins.SkinVariant v = all.get(i);
            if (q.isEmpty() || v.displayName().toLowerCase(Locale.ROOT).contains(q) || v.id().toLowerCase(Locale.ROOT).contains(q)) {
                this.filteredSkins.add(new SkinChoice(i, v));
            }
        }
        this.skinPos = 0;
        for (int i = 0; i < this.filteredSkins.size(); i++) {
            if (this.filteredSkins.get(i).realIndex() == preferRealIndex) {
                this.skinPos = i;
                break;
            }
        }
        this.syncPreviewImmediate();
    }

    private @Nullable SkinChoice selectedSkinChoice() {
        if (this.filteredSkins.isEmpty()) {
            return null;
        }
        return this.filteredSkins.get(Math.floorMod(this.skinPos, this.filteredSkins.size()));
    }

    private GirlEntity createOrGetPreview(GirlType form) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return null;
        }
        GirlEntity preview = this.previewCache.get(form);
        if (preview == null || preview.level() != mc.level) {
            preview = ModEntities.get(form).create(mc.level);
            if (preview == null) {
                return null;
            }
            preview.setDressed(true);
            preview.setSilent(true);
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                preview.setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
            }
            this.previewCache.put(form, preview);
        }
        return preview;
    }

    private void syncPreviewImmediate() {
        GirlType form = this.selectedForm();
        if (form == null) {
            return;
        }
        GirlEntity preview = this.createOrGetPreview(form);
        if (preview == null) {
            return;
        }
        SkinChoice choice = this.selectedSkinChoice();
        String skinId = choice != null ? choice.variant().id() : "";
        preview.setDressed(true);
        if (!skinId.equals(preview.getSkinId())) {
            preview.setSkinId(skinId);
        }
    }

    private @Nullable LivingEntity getPreviewEntity() {
        Minecraft mc = Minecraft.getInstance();
        GirlType form = this.selectedForm();
        if (form == null) {
            return mc.player;
        }
        GirlEntity preview = this.createOrGetPreview(form);
        if (preview == null) {
            return null;
        }
        this.syncPreviewImmediate();
        preview.tickCount = mc.player != null ? mc.player.tickCount : (int) (System.currentTimeMillis() / 50L);
        return preview;
    }

    @Override
    public void removed() {
        this.previewCache.clear();
        super.removed();
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        // Верхнее меню: выбор NPC
        this.addRenderableWidget(Button.builder(Component.literal("<"), b -> this.shiftForm(-1))
                .bounds(cx - 106, cy - 82, 22, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"), b -> this.shiftForm(1))
                .bounds(cx + 84, cy - 82, 22, 20).build());

        // Нижнее меню: выбор скина
        this.skinPrevButton = this.addRenderableWidget(Button.builder(Component.literal("<"), b -> this.shiftSkin(-1))
                .bounds(cx - 106, cy - 58, 22, 20).build());
        this.skinNextButton = this.addRenderableWidget(Button.builder(Component.literal(">"), b -> this.shiftSkin(1))
                .bounds(cx + 84, cy - 58, 22, 20).build());

        // Поле поиска скинов
        this.searchBox = new EditBox(this.font, cx - 106, cy - 33, 212, 16, Component.literal("Поиск скина..."));
        this.searchBox.setHint(Component.literal("Поиск скина..."));
        this.searchBox.setValue(this.searchQuery);
        this.searchBox.setResponder(text -> {
            this.searchQuery = text;
            this.rebuildSkinFilter(0);
            this.updateSkinButtons();
        });
        this.addRenderableWidget(this.searchBox);

        this.addRenderableWidget(Button.builder(Component.translatable("gui.sexmod.transform.pick"), b -> this.pick())
                .bounds(cx - 56, cy + 68, 112, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.sexmod.close"), b -> this.onClose())
                .bounds(cx - 45, cy + 92, 90, 20).build());

        this.updateSkinButtons();
    }

    private void updateSkinButtons() {
        boolean hasSkins = this.filteredSkins.size() > 1;
        if (this.skinPrevButton != null) {
            this.skinPrevButton.active = hasSkins;
        }
        if (this.skinNextButton != null) {
            this.skinNextButton.active = hasSkins;
        }
    }

    private void shiftForm(int delta) {
        if (this.forms.isEmpty()) {
            return;
        }
        this.formIndex = Math.floorMod(this.formIndex + delta, this.forms.size());
        this.rebuildSkinFilter(0);
        this.updateSkinButtons();
        GirlType form = this.selectedForm();
        if (form != null) {
            SkinPrefetcher.prefetchNeighbors(GirlSkins.forType(form), 0);
        }
    }

    private void shiftSkin(int delta) {
        if (this.filteredSkins.size() <= 1) {
            return;
        }
        this.skinPos = Math.floorMod(this.skinPos + delta, this.filteredSkins.size());
        this.syncPreviewImmediate();
        GirlType form = this.selectedForm();
        SkinChoice choice = this.selectedSkinChoice();
        if (form != null && choice != null) {
            SkinPrefetcher.prefetchNeighbors(GirlSkins.forType(form), choice.realIndex());
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0.0D) {
            int delta = scrollY > 0.0D ? -1 : 1;
            int cy = this.height / 2;
            if (mouseY >= cy - 86 && mouseY <= cy - 60) {
                this.shiftForm(delta);
            } else {
                this.shiftSkin(delta);
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void pick() {
        GirlType form = this.selectedForm();
        if (form == null) {
            ModPayloads.sendSelectGirlForm(-1, 0);
        } else {
            SkinChoice choice = this.selectedSkinChoice();
            int realIdx = choice != null ? choice.realIndex() : 0;
            ModPayloads.sendSelectGirlForm(form.ordinal(), realIdx);
        }
        this.onClose();
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        int cy = this.height / 2;
        graphics.fill(cx - 120, cy - 104, cx + 120, cy + 120, 0xCC140E1A);
        graphics.renderOutline(cx - 120, cy - 104, 240, 224, 0xCCFF69B4);
        graphics.fill(cx - 80, cy - 82, cx + 80, cy - 62, 0x8822162C);
        graphics.renderOutline(cx - 80, cy - 82, 160, 20, 0x88FF69B4);
        graphics.fill(cx - 80, cy - 58, cx + 80, cy - 38, 0x8822162C);
        graphics.renderOutline(cx - 80, cy - 58, 160, 20, 0x88FF69B4);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int cx = this.width / 2;
        int cy = this.height / 2;
        graphics.drawCenteredString(this.font, this.title, cx, cy - 97, 0xFFFF88CC);

        GirlType form = this.selectedForm();
        String formLabel = form == null
                ? "Человек (" + (this.formIndex + 1) + "/" + this.forms.size() + ")"
                : form.russianName + " (" + (this.formIndex + 1) + "/" + this.forms.size() + ")";
        graphics.drawCenteredString(this.font, formLabel, cx, cy - 76, 0xFFFFFFFF);

        String skinLabel;
        if (form == null) {
            skinLabel = "Обычный скин (1/1)";
        } else if (this.filteredSkins.isEmpty()) {
            skinLabel = "Ничего не найдено (0/0)";
        } else {
            SkinChoice choice = this.selectedSkinChoice();
            skinLabel = choice.variant().displayName() + " (" + (this.skinPos + 1) + "/" + this.filteredSkins.size() + ")";
        }
        graphics.drawCenteredString(this.font, skinLabel, cx, cy - 52, 0xFFFFB6E6);

        LivingEntity entity = this.getPreviewEntity();
        if (entity != null) {
            int size = form == GirlType.KOBOLD || form == GirlType.GOBLIN ? 38 : 31;
            graphics.flush();
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);

            if (form == null) {
                float yRot = entity.getYRot();
                float yRotO = entity.yRotO;
                float xRot = entity.getXRot();
                float xRotO = entity.xRotO;
                float yBody = entity.yBodyRot;
                float yBodyO = entity.yBodyRotO;
                float yHead = entity.yHeadRot;
                float yHeadO = entity.yHeadRotO;
                try {
                    renderingHumanPreview = true;
                    InventoryScreen.renderEntityInInventoryFollowsMouse(
                            graphics, cx - 50, cy - 12, cx + 50, cy + 62,
                            size, 0.0625F, mouseX, mouseY, entity);
                } finally {
                    renderingHumanPreview = false;
                    entity.setYRot(yRot);
                    entity.yRotO = yRotO;
                    entity.setXRot(xRot);
                    entity.xRotO = xRotO;
                    entity.yBodyRot = yBody;
                    entity.yBodyRotO = yBodyO;
                    entity.yHeadRot = yHead;
                    entity.yHeadRotO = yHeadO;
                }
            } else {
                InventoryScreen.renderEntityInInventoryFollowsMouse(
                        graphics, cx - 50, cy - 12, cx + 50, cy + 62,
                        size, 0.0625F, mouseX, mouseY, entity);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
