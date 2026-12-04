package com.chm.sexmod.registry;

import com.chm.sexmod.SexMod;
import com.chm.sexmod.worldgen.SafeJigsawStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, SexMod.MOD_ID);

    public static final DeferredHolder<StructureType<?>, StructureType<SafeJigsawStructure>> SAFE_JIGSAW =
            STRUCTURE_TYPES.register("safe_jigsaw", () -> () -> SafeJigsawStructure.CODEC);

    private ModStructures() {}

    public static void register(IEventBus bus) {
        STRUCTURE_TYPES.register(bus);
    }
}
