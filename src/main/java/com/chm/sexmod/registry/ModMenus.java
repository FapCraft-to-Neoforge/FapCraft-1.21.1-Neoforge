package com.chm.sexmod.registry;

import com.chm.sexmod.SexMod;
import com.chm.sexmod.inventory.GirlInventoryMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Реестр серверных контейнеров/меню мода. */
public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, SexMod.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<GirlInventoryMenu>> GIRL_INVENTORY = MENUS.register(
            "girl_inventory",
            () -> IMenuTypeExtension.create(GirlInventoryMenu::new)
    );

    private ModMenus() {}

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
    }
}
