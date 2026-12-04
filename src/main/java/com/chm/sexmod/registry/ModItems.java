package com.chm.sexmod.registry;

import com.chm.sexmod.GirlType;
import com.chm.sexmod.SexMod;
import com.chm.sexmod.item.AlliesLampItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SexMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SexMod.MOD_ID);
    public static final DeferredItem<Item> JENNY_EGG = egg(GirlType.JENNY);
    public static final DeferredItem<Item> ALLIES_LAMP = ITEMS.register("allies_lamp",
            () -> new AlliesLampItem(new Item.Properties()));

    static {
        for (GirlType type : GirlType.values()) {
            if (type != GirlType.JENNY) {
                egg(type);
            }
        }
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.sexmod"))
            .icon(() -> new ItemStack(JENNY_EGG.get()))
            .displayItems((parameters, output) -> {
                ITEMS.getEntries().forEach(item -> output.accept(item.get()));
                output.accept(PotionContents.createItemStack(Items.POTION, ModPotions.HORNY_POTION));
                output.accept(PotionContents.createItemStack(Items.SPLASH_POTION, ModPotions.HORNY_POTION));
                output.accept(PotionContents.createItemStack(Items.LINGERING_POTION, ModPotions.HORNY_POTION));
            })
            .build());

    private ModItems() {}

    private static DeferredItem<Item> egg(GirlType type) {
        return ITEMS.register(type.id + "_spawn_egg", () -> new DeferredSpawnEggItem(
                () -> ModEntities.get(type),
                type.eggPrimary,
                type.eggSecondary,
                new Item.Properties()));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
