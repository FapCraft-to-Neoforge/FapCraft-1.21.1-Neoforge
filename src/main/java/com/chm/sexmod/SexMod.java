package com.chm.sexmod;

import com.chm.sexmod.item.AlliesLampItem;
import com.chm.sexmod.network.ModPayloads;
import com.chm.sexmod.registry.ModAttachments;
import com.chm.sexmod.registry.ModEntities;
import com.chm.sexmod.registry.ModItems;
import com.chm.sexmod.registry.ModMenus;
import com.chm.sexmod.registry.ModPotions;
import com.chm.sexmod.registry.ModSounds;
import com.chm.sexmod.registry.ModStructures;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(SexMod.MOD_ID)
public final class SexMod {
    public static final String MOD_ID = "sexmod";
    public static final Logger LOGGER = LoggerFactory.getLogger("FapCraft CHM");

    public SexMod(IEventBus modBus) {
        ModSounds.register(modBus);
        ModAttachments.register(modBus);
        ModPotions.register(modBus);
        ModEntities.register(modBus);
        ModItems.register(modBus);
        ModMenus.register(modBus);
        ModStructures.register(modBus);
        modBus.addListener(ModEntities::createAttributes);

        NeoForge.EVENT_BUS.addListener(ModPotions::registerBrewingRecipes);
        NeoForge.EVENT_BUS.addListener(SexMod::onUseItemFinish);
        NeoForge.EVENT_BUS.addListener(SexMod::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(SexMod::onPlayerLogin);
        NeoForge.EVENT_BUS.addListener(SexMod::onPlayerLogout);
        NeoForge.EVENT_BUS.addListener(SexMod::onPlayerRespawn);
        NeoForge.EVENT_BUS.addListener(SexMod::onPlayerClone);
        NeoForge.EVENT_BUS.addListener(SexMod::onPlayerChangedDimension);
        NeoForge.EVENT_BUS.addListener(SexMod::onStartTracking);
        LOGGER.info("FapCraft CHM: Minecraft 1.21.1, NeoForge 21.1.267, GeckoLib 4.9.3");
    }

    /** Питьевое зелье возбуждения на игроке открывает выбор превращения в NPC. */
    private static void onUseItemFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player
                && event.getItem().is(Items.POTION)
                && ModPotions.isHornyPotionStack(event.getItem())) {
            ModPayloads.sendOpenTransformScreen(player);
        }
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        AlliesLampItem.tickPlayer(event.getEntity());
    }

    private static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.setData(ModAttachments.LAMP_RUB_TICKS, -1);
            ModPayloads.syncGirlFormToTrackingAndSelf(player);
        }
    }

    private static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        event.getEntity().setData(ModAttachments.LAMP_RUB_TICKS, -1);
    }

    private static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.setData(ModAttachments.LAMP_RUB_TICKS, -1);
            ModPayloads.syncGirlFormToTrackingAndSelf(player);
        }
    }

    private static void onPlayerClone(PlayerEvent.Clone event) {
        var original = event.getOriginal();
        var updated = event.getEntity();
        updated.setData(ModAttachments.GIRL_FORM, original.getData(ModAttachments.GIRL_FORM));
        updated.setData(ModAttachments.GIRL_SKIN, original.getData(ModAttachments.GIRL_SKIN));
        updated.setData(ModAttachments.LAMP_RUB_TICKS, -1);
    }

    private static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModPayloads.syncGirlFormToTrackingAndSelf(player);
        }
    }

    private static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer watcher && event.getTarget() instanceof ServerPlayer target) {
            ModPayloads.syncGirlFormToWatcher(target, watcher);
        }
    }
}
