package com.chm.sexmod.inventory;

import com.chm.sexmod.entity.GirlEntity;
import com.chm.sexmod.registry.ModMenus;
import com.mojang.datafixers.util.Pair;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Контейнер экипировки и рюкзака спутницы:
 * 0..3 — броня (HEAD, CHEST, LEGS, FEET), 4 — основная рука (оружие/инструмент),
 * 5 — левая рука (щит/предмет), 6..13 — 8 слотов хранения.
 */
public final class GirlInventoryMenu extends AbstractContainerMenu {
    public static final int ARMOR_START = 0;
    public static final int ARMOR_COUNT = 4;
    public static final int MAINHAND_SLOT = 4;
    public static final int OFFHAND_SLOT = 5;
    public static final int STORAGE_START = 6;
    public static final int STORAGE_COUNT = 8;
    public static final int GIRL_TOTAL_SLOTS = 14;

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final ResourceLocation[] EMPTY_ARMOR_SPRITES = {
            InventoryMenu.EMPTY_ARMOR_SLOT_HELMET,
            InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
            InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
    };

    private final @Nullable GirlEntity girl;
    private final Container girlContainer;

    public GirlInventoryMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInventory, resolveGirl(playerInventory, buf));
    }

    private static @Nullable GirlEntity resolveGirl(Inventory playerInventory, @Nullable RegistryFriendlyByteBuf buf) {
        if (buf == null) {
            return null;
        }
        int id = buf.readVarInt();
        return playerInventory.player.level().getEntity(id) instanceof GirlEntity girl ? girl : null;
    }

    public GirlInventoryMenu(int containerId, Inventory playerInventory, @Nullable GirlEntity girl) {
        super(ModMenus.GIRL_INVENTORY.get(), containerId);
        this.girl = girl;
        this.girlContainer = girl != null ? girl.getCompanionInventory() : new SimpleContainer(GIRL_TOTAL_SLOTS);
        checkContainerSize(this.girlContainer, GIRL_TOTAL_SLOTS);

        // 0..3: броня слева от превью
        for (int i = 0; i < ARMOR_COUNT; i++) {
            EquipmentSlot slotType = ARMOR_SLOTS[i];
            ResourceLocation emptySprite = EMPTY_ARMOR_SPRITES[i];
            this.addSlot(new Slot(this.girlContainer, i, 8, 18 + i * 18) {
                @Override
                public int getMaxStackSize() {
                    return 1;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    if (stack.getItem() instanceof ArmorItem armor) {
                        return armor.getEquipmentSlot() == slotType;
                    }
                    if (stack.getItem() instanceof Equipable equipable) {
                        return equipable.getEquipmentSlot() == slotType;
                    }
                    return false;
                }

                @Override
                public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                    return Pair.of(InventoryMenu.BLOCK_ATLAS, emptySprite);
                }

                @Override
                public void setChanged() {
                    super.setChanged();
                    if (girl != null && !girl.level().isClientSide()) {
                        girl.setItemSlot(slotType, this.getItem());
                    }
                }
            });
        }

        // 4: основная рука (оружие / кирка / топор / лук)
        this.addSlot(new Slot(this.girlContainer, MAINHAND_SLOT, 84, 18) {
            @Override
            public void setChanged() {
                super.setChanged();
                if (girl != null && !girl.level().isClientSide()) {
                    girl.setItemSlot(EquipmentSlot.MAINHAND, this.getItem());
                }
            }
        });

        // 5: вторая рука (щит / факел / предмет)
        this.addSlot(new Slot(this.girlContainer, OFFHAND_SLOT, 104, 18) {
            @Override
            public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                return Pair.of(InventoryMenu.BLOCK_ATLAS, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD);
            }

            @Override
            public void setChanged() {
                super.setChanged();
                if (girl != null && !girl.level().isClientSide()) {
                    girl.setItemSlot(EquipmentSlot.OFFHAND, this.getItem());
                }
            }
        });

        // 6..13: 8 слотов рюкзака (2 x 4)
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 4; col++) {
                int idx = STORAGE_START + row * 4 + col;
                this.addSlot(new Slot(this.girlContainer, idx, 84 + col * 18, 44 + row * 18));
            }
        }

        // 14..40: инвентарь игрока (3 x 9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 102 + row * 18));
            }
        }

        // 41..49: хотбар игрока
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 160));
        }
    }

    public @Nullable GirlEntity getGirl() {
        return this.girl;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.girl != null && this.girl.isAlive() && player.distanceToSqr(this.girl) <= 64.0D;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < GIRL_TOTAL_SLOTS) {
            if (!this.moveItemStackTo(stack, GIRL_TOTAL_SLOTS, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            boolean moved = false;
            for (int i = ARMOR_START; i < ARMOR_COUNT; i++) {
                if (this.slots.get(i).mayPlace(stack) && !this.slots.get(i).hasItem()) {
                    moved = this.moveItemStackTo(stack, i, i + 1, false);
                    if (moved) {
                        break;
                    }
                }
            }
            if (!moved && stack.getItem() instanceof net.minecraft.world.item.ShieldItem && !this.slots.get(OFFHAND_SLOT).hasItem()) {
                moved = this.moveItemStackTo(stack, OFFHAND_SLOT, OFFHAND_SLOT + 1, false);
            }
            if (!moved && !this.slots.get(MAINHAND_SLOT).hasItem()) {
                moved = this.moveItemStackTo(stack, MAINHAND_SLOT, MAINHAND_SLOT + 1, false);
            }
            if (!moved) {
                if (!this.moveItemStackTo(stack, STORAGE_START, GIRL_TOTAL_SLOTS, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }
}
