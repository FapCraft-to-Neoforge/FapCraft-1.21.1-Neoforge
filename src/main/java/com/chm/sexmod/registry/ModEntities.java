package com.chm.sexmod.registry;

import com.chm.sexmod.GirlType;
import com.chm.sexmod.SexMod;
import com.chm.sexmod.entity.GirlEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, SexMod.MOD_ID);
    private static final Map<GirlType, DeferredHolder<EntityType<?>, EntityType<GirlEntity>>> GIRLS = new EnumMap<>(GirlType.class);

    static {
        for (GirlType type : GirlType.values()) {
            GIRLS.put(type, ENTITY_TYPES.register(type.id, () -> EntityType.Builder
                    .<GirlEntity>of((entityType, level) -> new GirlEntity(entityType, level, type), MobCategory.CREATURE)
                    .sized(type.width, type.height)
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build(SexMod.MOD_ID + ":" + type.id)));
        }
    }

    private ModEntities() {}

    public static void register(IEventBus bus) {
        ENTITY_TYPES.register(bus);
    }

    public static EntityType<GirlEntity> get(GirlType type) {
        return GIRLS.get(type).get();
    }

    public static void createAttributes(EntityAttributeCreationEvent event) {
        for (GirlType type : GirlType.values()) {
            event.put(get(type), GirlEntity.createAttributes().build());
        }
    }
}
