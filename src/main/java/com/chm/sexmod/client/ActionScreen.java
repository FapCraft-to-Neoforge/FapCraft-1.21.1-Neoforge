package com.chm.sexmod.client;

import com.chm.sexmod.AnimationIndex;
import com.chm.sexmod.GirlActions;
import com.chm.sexmod.GirlSkins;
import com.chm.sexmod.GirlType;
import com.chm.sexmod.entity.GirlEntity;
import com.chm.sexmod.network.ModPayloads;
import com.chm.sexmod.registry.ModEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Меню взаимодействия ПКМ: выбор скина сверху (как на схеме), иконки цен и отступ перед Помахать/Одеться. */
public final class ActionScreen extends Screen {
    private static final int PAGE_SIZE = 7;

    private record Option(int actionIndex, Component label, @Nullable ItemStack price, boolean casual) {}
    private record SideCmd(int cmdId, ItemStack icon, String label, String tooltip) {}

    private final GirlEntity girl;
    private final List<GirlSkins.SkinVariant> allSkins;
    private final List<GirlSkins.SkinVariant> skins = new ArrayList<>();
    private int skinIndex;
    private final @Nullable GirlEntity skinPreview;
    private String skinSearchQuery = "";
    private EditBox skinSearchBox;
    private boolean preserveSkinSearchFocus = false;
    private final List<Option> allSceneOptions = new ArrayList<>();
    private final List<Option> sceneOptions = new ArrayList<>();
    private final List<Option> casualOptions = new ArrayList<>();
    private final List<Option> visibleOptions = new ArrayList<>();
    private final List<Button> actionButtons = new ArrayList<>();
    private final List<Integer> actionButtonOffsets = new ArrayList<>();
    private final List<SideCmd> sideCommands = new ArrayList<>();
    private final List<Button> sideButtons = new ArrayList<>();
    private int page;
    private long openedAtMs;
    private int separatorY = -1;
    private int rightTopY = 60;
    private String searchQuery = "";
    private EditBox searchBox;
    private boolean preserveSearchFocus = false;

    public ActionScreen(GirlEntity girl) {
        super(Component.translatable("gui.sexmod.title", girl.getDisplayName()));
        this.girl = girl;
        this.allSkins = GirlSkins.forType(girl.girlType());
        this.skins.addAll(this.allSkins);
        this.skinIndex = 0;
        String activeSkin = girl.getSkinId();
        for (int i = 0; i < this.skins.size(); i++) {
            if (this.skins.get(i).id().equalsIgnoreCase(activeSkin)) {
                this.skinIndex = i;
                break;
            }
        }
        Minecraft mc = Minecraft.getInstance();
        this.skinPreview = mc.level != null ? ModEntities.get(girl.girlType()).create(mc.level) : null;
        if (this.skinPreview != null) {
            this.skinPreview.setDressed(girl.isDressed());
            this.skinPreview.setSkinId(this.skins.get(this.skinIndex).id());
            for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
                this.skinPreview.setItemSlot(slot, girl.getItemBySlot(slot).copy());
            }
        }

        this.rebuildSceneOptions();
        List<GirlActions.Action> all = GirlActions.forType(girl.girlType());
        for (int i = 0; i < all.size(); i++) {
            GirlActions.Action action = all.get(i);
            if (action.casual()) {
                this.addOption(i, action);
            }
        }
        if (girl.girlType().hasOutfit()) {
            if (girl.isDressed()) {
                ItemStack stripCost = girl.girlType() == GirlType.JENNY ? new ItemStack(Items.GOLD_INGOT, 1) : null;
                this.casualOptions.add(new Option(ModPayloads.ACTION_STRIP, Component.translatable("action.sexmod.strip"), stripCost, true));
            } else {
                this.casualOptions.add(new Option(ModPayloads.ACTION_DRESS, Component.translatable("action.sexmod.dress"), null, true));
            }
        }
    }

    private void addOption(int actionIndex, GirlActions.Action action) {
        Component name = action.displayComponent();
        ItemStack cost = action.cost() != null && action.count() > 0
                ? new ItemStack(action.cost(), action.count())
                : null;
        Option opt = new Option(actionIndex, name, cost, action.casual());
        if (action.casual()) {
            this.casualOptions.add(opt);
        } else {
            this.allSceneOptions.add(opt);
            this.sceneOptions.add(opt);
        }
    }

    private void applySearchFilter(String query) {
        this.searchQuery = query;
        this.sceneOptions.clear();
        String q = query.trim().toLowerCase(java.util.Locale.ROOT);
        for (Option opt : this.allSceneOptions) {
            if (q.isEmpty() || opt.label().getString().toLowerCase(java.util.Locale.ROOT).contains(q)) {
                this.sceneOptions.add(opt);
            }
        }
        this.page = 0;
        this.preserveSearchFocus = true;
        this.preserveSkinSearchFocus = false;
        this.rebuildWidgets();
        this.preserveSearchFocus = false;
        if (this.searchBox != null) {
            this.setFocused(this.searchBox);
            this.searchBox.setFocused(true);
        }
    }

    private void applySkinSearchFilter(String query) {
        this.skinSearchQuery = query;
        this.skins.clear();
        String q = query.trim().toLowerCase(java.util.Locale.ROOT);
        for (GirlSkins.SkinVariant sv : this.allSkins) {
            if (q.isEmpty()
                    || sv.displayName().toLowerCase(java.util.Locale.ROOT).contains(q)
                    || sv.id().toLowerCase(java.util.Locale.ROOT).contains(q)) {
                this.skins.add(sv);
            }
        }
        if (!this.skins.isEmpty()) {
            this.skinIndex = 0;
            this.applySelectedSkin();
        }
        this.preserveSkinSearchFocus = true;
        this.preserveSearchFocus = false;
        this.rebuildWidgets();
        this.preserveSkinSearchFocus = false;
        if (this.skinSearchBox != null) {
            this.setFocused(this.skinSearchBox);
            this.skinSearchBox.setFocused(true);
        }
    }

    @Override
    protected void init() {
        this.openedAtMs = System.currentTimeMillis();
        this.visibleOptions.clear();
        this.actionButtons.clear();
        this.actionButtonOffsets.clear();
        this.sideCommands.clear();
        this.sideButtons.clear();
        this.separatorY = -1;

        this.rebuildSideMenu();

        int btnW = 142;
        int x = Math.max(120, this.width - btnW - 56);
        int start = this.page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, this.sceneOptions.size());

        boolean hasSkins = this.allSkins.size() > 1;
        int sceneRows = Math.max(1, end - start);
        int casualRows = this.casualOptions.isEmpty() ? 0 : (this.casualOptions.size() <= 2 ? 1 : this.casualOptions.size());
        int extraSpace = casualRows > 0 ? 10 : 0;
        int blockTopOffset = hasSkins ? 144 : 58;
        int listH = (sceneRows + casualRows) * 24 + extraSpace;
        int topY = Math.max(blockTopOffset, (this.height - listH) / 2 + (hasSkins ? 46 : 12));
        this.rightTopY = topY;

        int headerW = btnW + 58;
        int headerX = x - 58;
        int headerY = topY - 54;

        if (hasSkins) {
            if (!this.skins.isEmpty()) {
                SkinPrefetcher.prefetchNeighbors(this.skins, this.skinIndex);
            }
            this.skinSearchBox = new EditBox(this.font, headerX, headerY - 88, headerW, 18, Component.literal("Поиск скина..."));
            this.skinSearchBox.setHint(Component.literal("Поиск скина..."));
            this.skinSearchBox.setValue(this.skinSearchQuery);
            this.skinSearchBox.setResponder(this::applySkinSearchFilter);
            this.addRenderableWidget(this.skinSearchBox);

            int skinBoxCenterX = x + btnW / 2 - 24;
            int arrowY = headerY - 28;
            this.addRenderableWidget(Button.builder(Component.literal("<"), b -> this.shiftSkin(-1))
                    .bounds(skinBoxCenterX - 44, arrowY, 20, 18).build());
            this.addRenderableWidget(Button.builder(Component.literal(">"), b -> this.shiftSkin(1))
                    .bounds(skinBoxCenterX + 24, arrowY, 20, 18).build());
        }

        this.searchBox = new EditBox(this.font, headerX, topY - 23, headerW, 18, Component.literal("Поиск сцен..."));
        this.searchBox.setHint(Component.literal("Поиск сцен..."));
        this.searchBox.setValue(this.searchQuery);
        this.searchBox.setResponder(this::applySearchFilter);
        this.addRenderableWidget(this.searchBox);

        int y = topY;
        for (int i = start; i < end; i++) {
            Option option = this.sceneOptions.get(i);
            Button btn = Button.builder(option.label(), b -> this.choose(option))
                    .bounds(x, y, btnW, 20)
                    .build();
            this.addRenderableWidget(btn);
            this.visibleOptions.add(option);
            this.actionButtons.add(btn);
            this.actionButtonOffsets.add(0);
            y += 24;
        }

        if (!this.casualOptions.isEmpty()) {
            if (end > start) {
                this.separatorY = y + 2;
                y += 10;
            }
            if (this.casualOptions.size() == 2) {
                int halfW = (btnW - 4) / 2;
                Option left = this.casualOptions.get(0);
                Option right = this.casualOptions.get(1);
                Button leftBtn = Button.builder(left.label(), b -> this.choose(left))
                        .bounds(x, y, halfW, 20).build();
                Button rightBtn = Button.builder(right.label(), b -> this.choose(right))
                        .bounds(x + halfW + 4, y, halfW, 20).build();
                this.addRenderableWidget(leftBtn);
                this.addRenderableWidget(rightBtn);
                this.visibleOptions.add(left);
                this.actionButtons.add(leftBtn);
                this.actionButtonOffsets.add(0);
                this.visibleOptions.add(right);
                this.actionButtons.add(rightBtn);
                this.actionButtonOffsets.add(halfW + 4);
                y += 24;
            } else {
                for (Option option : this.casualOptions) {
                    Button btn = Button.builder(option.label(), b -> this.choose(option))
                            .bounds(x, y, btnW, 20).build();
                    this.addRenderableWidget(btn);
                    this.visibleOptions.add(option);
                    this.actionButtons.add(btn);
                    this.actionButtonOffsets.add(0);
                    y += 24;
                }
            }
        }

        int footerY = Math.min(this.height - 26, y + 6);
        if (this.page > 0) {
            this.addRenderableWidget(Button.builder(Component.translatable("gui.sexmod.prev"), b -> this.turn(-1))
                    .bounds(x - 60, footerY, 56, 20).build());
        }
        if (end < this.sceneOptions.size()) {
            this.addRenderableWidget(Button.builder(Component.translatable("gui.sexmod.next"), b -> this.turn(1))
                    .bounds(x, footerY, 56, 20).build());
        }
        this.addRenderableWidget(Button.builder(Component.translatable("gui.sexmod.close"), b -> this.onClose())
                .bounds(x + btnW - 72, footerY, 72, 20).build());

        if (this.preserveSkinSearchFocus && this.skinSearchBox != null) {
            this.setFocused(this.skinSearchBox);
            this.skinSearchBox.setFocused(true);
        } else if (this.preserveSearchFocus && this.searchBox != null) {
            this.setFocused(this.searchBox);
            this.searchBox.setFocused(true);
        }
    }

    private void applySelectedSkin() {
        if (this.skins.isEmpty()) {
            return;
        }
        GirlSkins.SkinVariant selected = this.skins.get(this.skinIndex);
        String nextId = selected.id();
        this.girl.setSkinId(nextId);
        if (this.skinPreview != null) {
            this.skinPreview.setSkinId(nextId);
        }
        int fullIndex = Math.max(0, this.allSkins.indexOf(selected));
        ModPayloads.sendSelectSkin(this.girl.getId(), fullIndex);
        SkinPrefetcher.prefetchNeighbors(this.skins, this.skinIndex);
        this.rebuildSceneOptions();
        this.sceneOptions.clear();
        String q = this.searchQuery.trim().toLowerCase(java.util.Locale.ROOT);
        for (Option opt : this.allSceneOptions) {
            if (q.isEmpty() || opt.label().getString().toLowerCase(java.util.Locale.ROOT).contains(q)) {
                this.sceneOptions.add(opt);
            }
        }
        this.page = 0;
    }

    private void shiftSkin(int delta) {
        if (this.skins.isEmpty()) {
            return;
        }
        this.skinIndex = Math.floorMod(this.skinIndex + delta, this.skins.size());
        this.applySelectedSkin();
        this.rebuildWidgets();
    }

    private void rebuildSceneOptions() {
        this.allSceneOptions.clear();
        this.sceneOptions.clear();
        GirlSkins.SkinVariant activeSkin = this.skins.isEmpty() ? null : this.skins.get(this.skinIndex);
        AnimationIndex animIndex = AnimationIndex.get(this.girl.girlType());
        java.util.Set<String> skinBones = activeSkin != null ? GirlSkins.geoBones(activeSkin) : java.util.Set.of();
        List<GirlActions.Action> all = GirlActions.forType(this.girl.girlType());
        List<Option> skinMatched = new ArrayList<>();
        List<Option> general = new ArrayList<>();

        for (int i = 0; i < all.size(); i++) {
            GirlActions.Action action = all.get(i);
            if (action.casual()) {
                continue;
            }
            if (!action.id().startsWith("ext_")) {
                general.add(this.createOption(i, action, false));
                continue;
            }
            if (activeSkin != null && matchesSkin(action, activeSkin)) {
                skinMatched.add(this.createOption(i, action, true));
                continue;
            }
            if (isSkeletonCompatible(action, animIndex, skinBones)) {
                general.add(this.createOption(i, action, false));
            }
        }

        this.allSceneOptions.addAll(skinMatched);
        this.allSceneOptions.addAll(general);
        this.sceneOptions.addAll(this.allSceneOptions);
    }

    private Option createOption(int actionIndex, GirlActions.Action action, boolean highlight) {
        Component name = highlight
                ? Component.literal("★ ").append(action.displayComponent())
                : action.displayComponent();
        ItemStack cost = action.cost() != null && action.count() > 0
                ? new ItemStack(action.cost(), action.count())
                : null;
        return new Option(actionIndex, name, cost, action.casual());
    }

    private static boolean isSkeletonCompatible(GirlActions.Action action, AnimationIndex animIndex, java.util.Set<String> skinBones) {
        if (skinBones.isEmpty()) {
            return true;
        }
        java.util.Set<String> usedBones = new java.util.HashSet<>();
        for (String stage : action.stages()) {
            AnimationIndex.Clip clip = animIndex.clip(stage);
            if (clip != null) {
                usedBones.addAll(clip.bones());
            }
        }
        if (usedBones.isEmpty()) {
            return true;
        }
        for (String core : java.util.List.of("pelvis", "hips", "hip", "boobs", "boob", "upperbody", "body", "torso")) {
            if (usedBones.contains(core) && !skinBones.contains(core)) {
                return false;
            }
        }
        int matched = 0;
        for (String bone : usedBones) {
            if (skinBones.contains(bone)) {
                matched++;
            }
        }
        return matched * 10 >= usedBones.size() * 6;
    }

    private static boolean matchesSkin(GirlActions.Action action, GirlSkins.SkinVariant skin) {
        if ("default".equalsIgnoreCase(skin.id())) {
            return false;
        }
        String actionId = normalizeToken(action.id());
        String actionLabel = action.customLabel() != null ? normalizeToken(action.customLabel()) : "";
        String skinId = normalizeToken(skin.id().startsWith("ext_") ? skin.id().substring(4) : skin.id());
        String skinName = normalizeToken(skin.displayName());
        if (skinId.length() >= 3 && (actionId.contains(skinId) || actionLabel.contains(skinId))) {
            return true;
        }
        return skinName.length() >= 3 && (actionId.contains(skinName) || actionLabel.contains(skinName));
    }

    private static String normalizeToken(String raw) {
        return raw.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9а-яё]+", "");
    }

    @Override
    public void tick() {
        if (!this.girl.isAlive() || this.girl.inScene()) {
            this.onClose();
        }
    }

    private void rebuildSideMenu() {
        this.sideCommands.clear();
        this.sideButtons.clear();
        int leftX = 16;
        int panelW = 112;
        int topY = Math.max(46, (this.height - 136) / 2);

        String homeHint = this.girl.getHomePos()
                .map(p -> p.getX() + ", " + p.getY() + ", " + p.getZ())
                .orElse("Не задан");

        this.sideCommands.add(new SideCmd(
                ModPayloads.CMD_OPEN_INVENTORY,
                new ItemStack(Items.IRON_CHESTPLATE),
                "Инвентарь",
                "Броня, оружие, щит и рюкзак"));
        this.sideCommands.add(new SideCmd(
                ModPayloads.CMD_TOGGLE_FOLLOW,
                new ItemStack(Items.LEAD),
                this.girl.isFollowing() ? "Стоп" : "Следовать",
                this.girl.isFollowing() ? "Остановить следование" : "Идти за тобой"));
        this.sideCommands.add(new SideCmd(
                ModPayloads.CMD_SET_HOME,
                new ItemStack(Items.RED_BED),
                "Задать дом",
                "Текущий дом: " + homeHint));
        this.sideCommands.add(new SideCmd(
                ModPayloads.CMD_GO_HOME,
                new ItemStack(Items.OAK_DOOR),
                "Идти домой",
                this.girl.getHomePos().isPresent() ? "Отправить домой (" + homeHint + ")" : "Сначала задай дом!"));
        this.sideCommands.add(new SideCmd(
                ModPayloads.CMD_TOGGLE_GUARD,
                new ItemStack(Items.DIAMOND_SWORD),
                this.girl.isGuarding() ? "Охрана: ВКЛ" : "Охрана: ВЫКЛ",
                "Защищать тебя и отбиваться от врагов"));

        for (int i = 0; i < this.sideCommands.size(); i++) {
            SideCmd cmd = this.sideCommands.get(i);
            int by = topY + i * 24;
            Button btn = Button.builder(Component.literal("   " + cmd.label()), b -> this.runSideCommand(cmd.cmdId()))
                    .bounds(leftX, by, panelW, 20)
                    .build();
            if (cmd.cmdId() == ModPayloads.CMD_GO_HOME) {
                btn.active = this.girl.getHomePos().isPresent();
            }
            this.addRenderableWidget(btn);
            this.sideButtons.add(btn);
        }
    }

    private void runSideCommand(int cmdId) {
        ModPayloads.sendCompanionCommand(this.girl.getId(), cmdId);
        switch (cmdId) {
            case ModPayloads.CMD_OPEN_INVENTORY -> this.onClose();
            case ModPayloads.CMD_TOGGLE_FOLLOW -> {
                this.girl.setFollowing(!this.girl.isFollowing());
                this.rebuildWidgets();
            }
            case ModPayloads.CMD_SET_HOME -> {
                this.girl.setHomePos(this.girl.blockPosition());
                this.rebuildWidgets();
            }
            case ModPayloads.CMD_GO_HOME -> {
                this.girl.setGoingHome(true);
                this.onClose();
            }
            case ModPayloads.CMD_TOGGLE_GUARD -> {
                this.girl.setGuarding(!this.girl.isGuarding());
                this.rebuildWidgets();
            }
            default -> {}
        }
    }

    private void turn(int delta) {
        int totalPages = Math.max(1, (this.sceneOptions.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        this.page = Math.floorMod(this.page + delta, totalPages);
        this.rebuildWidgets();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0.0D && !this.sceneOptions.isEmpty()) {
            int delta = scrollY > 0.0D ? -1 : 1;
            int totalPages = Math.max(1, (this.sceneOptions.size() + PAGE_SIZE - 1) / PAGE_SIZE);
            if (totalPages > 1) {
                this.turn(delta);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void choose(Option option) {
        ModPayloads.sendAction(this.girl.getId(), option.actionIndex());
        this.onClose();
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        int btnW = 142;
        int targetX = Math.max(120, this.width - btnW - 56);
        int listTop = this.rightTopY;
        int headerW = btnW + 58;
        int headerX = targetX - 58;
        int headerY = listTop - 54;

        if (this.skins.size() > 1) {
            int skinBoxY = headerY - 66;
            graphics.fill(headerX, skinBoxY, headerX + headerW, headerY - 4, 0xCC160E20);
            graphics.renderOutline(headerX, skinBoxY, headerW, 62, 0xCCFF69B4);
        }
        graphics.fill(headerX, headerY, headerX + headerW, headerY + 26, 0xCC181020);
        graphics.renderOutline(headerX, headerY, headerW, 26, 0xCCFF69B4);

        if (!this.sideButtons.isEmpty()) {
            int sx = this.sideButtons.getFirst().getX() - 6;
            int sy = this.sideButtons.getFirst().getY() - 18;
            int sw = 124;
            int sh = this.sideButtons.size() * 24 + 22;
            graphics.fill(sx, sy, sx + sw, sy + sh, 0xCC160E20);
            graphics.renderOutline(sx, sy, sw, sh, 0xCCFF69B4);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float slide = Math.min(1.0F, (System.currentTimeMillis() - this.openedAtMs) / 140.0F);
        int btnW = 142;
        int targetX = Math.max(120, this.width - btnW - 56);
        int animatedX = Math.round(targetX + (1.0F - slide) * 65.0F);
        for (int i = 0; i < this.actionButtons.size(); i++) {
            int offset = i < this.actionButtonOffsets.size() ? this.actionButtonOffsets.get(i) : 0;
            this.actionButtons.get(i).setX(animatedX + offset);
        }

        super.render(graphics, mouseX, mouseY, partialTick);

        int listTop = this.rightTopY;
        int headerW = btnW + 58;
        int headerX = targetX - 58;
        int headerY = listTop - 54;

        if (this.allSkins.size() > 1) {
            int skinBoxY = headerY - 66;
            if (!this.skins.isEmpty()) {
                String skinName = this.skins.get(this.skinIndex).displayName();
                String skinHeader = "Скин (" + (this.skinIndex + 1) + "/" + this.skins.size() + "): " + skinName;
                graphics.drawCenteredString(this.font, Component.literal(skinHeader), headerX + headerW / 2, skinBoxY + 4, 0xFFFFB6E6);
                if (this.skinPreview != null) {
                    int cx = targetX + btnW / 2 - 24;
                    int scale = this.girl.girlType() == GirlType.KOBOLD || this.girl.girlType() == GirlType.GOBLIN ? 26 : 21;
                    InventoryScreen.renderEntityInInventoryFollowsMouse(
                            graphics, cx - 22, skinBoxY + 14, cx + 22, headerY - 6,
                            scale, 0.0625F, mouseX, mouseY, this.skinPreview);
                }
            } else {
                graphics.drawCenteredString(this.font, Component.literal("Скин: не найдено"), headerX + headerW / 2, skinBoxY + 4, 0xFFFF8888);
            }
        }

        boolean isFree = this.girl.isHornyFree();
        graphics.drawCenteredString(this.font, this.title, headerX + headerW / 2, headerY + 4, 0xFFFFFFFF);
        if (isFree) {
            graphics.drawCenteredString(this.font, Component.literal("Зелье: всё бесплатно~"), headerX + headerW / 2, headerY + 14, 0xFFFF88CC);
        } else if (this.girl.girlType().hasOutfit()) {
            String state = this.girl.isDressed() ? "В одежде" : "Без одежды";
            graphics.drawCenteredString(this.font, Component.literal(state), headerX + headerW / 2, headerY + 14, 0xFFD0C0D8);
        }

        if (this.separatorY > 0) {
            graphics.fill(animatedX + 6, this.separatorY, animatedX + btnW - 6, this.separatorY + 1, 0x66FF88CC);
        }

        int totalPages = Math.max(1, (this.sceneOptions.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (totalPages > 1) {
            int footerTextY = Math.min(this.height - 26, (this.actionButtons.isEmpty() ? this.height / 2 : this.actionButtons.getLast().getY() + 24) + 6) - 10;
            String pageStr = "Стр. " + (this.page + 1) + "/" + totalPages;
            graphics.drawCenteredString(this.font, Component.literal(pageStr), targetX + btnW / 2, footerTextY, 0xFFD0C0D8);
        }

        String sideTooltip = null;
        if (!this.sideButtons.isEmpty()) {
            int sx = this.sideButtons.getFirst().getX() - 6;
            int sy = this.sideButtons.getFirst().getY() - 18;
            graphics.drawCenteredString(this.font, Component.literal("Спутница"), sx + 62, sy + 5, 0xFFFFB6E6);
            for (int i = 0; i < this.sideButtons.size(); i++) {
                Button btn = this.sideButtons.get(i);
                SideCmd cmd = this.sideCommands.get(i);
                graphics.renderItem(cmd.icon(), btn.getX() + 3, btn.getY() + 2);
                if (mouseX >= btn.getX() && mouseX <= btn.getX() + btn.getWidth()
                        && mouseY >= btn.getY() && mouseY <= btn.getY() + btn.getHeight()) {
                    sideTooltip = cmd.tooltip();
                }
            }
        }

        ItemStack hoveredStack = null;
        for (int i = 0; i < this.visibleOptions.size(); i++) {
            Option opt = this.visibleOptions.get(i);
            ItemStack price = opt.price();
            if (price == null || price.isEmpty()) {
                continue;
            }
            Button btn = this.actionButtons.get(i);
            int offset = i < this.actionButtonOffsets.size() ? this.actionButtonOffsets.get(i) : 0;
            int badgeW = 48;
            int badgeH = 20;
            int badgeX = offset > 0 ? btn.getX() + btn.getWidth() + 4 : btn.getX() - badgeW - 6;
            int badgeY = btn.getY();

            graphics.fill(badgeX, badgeY, badgeX + badgeW, badgeY + badgeH, 0xE6100010);
            graphics.renderOutline(badgeX, badgeY, badgeW, badgeH, isFree ? 0xCC55FF88 : 0xCC5000FF);

            graphics.renderItem(price, badgeX + 3, badgeY + 2);
            if (isFree) {
                graphics.drawString(this.font, "0×", badgeX + 24, badgeY + 6, 0xFF66FF99, true);
            } else {
                graphics.drawString(this.font, price.getCount() + "×", badgeX + 24, badgeY + 6, 0xFFFFFFFF, true);
            }

            if (mouseX >= badgeX && mouseX <= badgeX + badgeW && mouseY >= badgeY && mouseY <= badgeY + badgeH) {
                hoveredStack = price;
            }
        }

        if (hoveredStack != null) {
            Component tip = isFree
                    ? Component.literal("Бесплатно (эффект зелья)")
                    : Component.literal(hoveredStack.getHoverName().getString() + " ×" + hoveredStack.getCount());
            graphics.renderTooltip(this.font, tip, mouseX, mouseY);
        } else if (sideTooltip != null) {
            graphics.renderTooltip(this.font, Component.literal(sideTooltip), mouseX, mouseY);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
