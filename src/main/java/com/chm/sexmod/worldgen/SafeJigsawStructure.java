package com.chm.sexmod.worldgen;

import com.chm.sexmod.registry.ModStructures;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

import java.util.Optional;

/**
 * Поверхностная / океанская структура с проверкой 5 точек (центр + 4 угла),
 * чтобы дома не спавнились в воде или на крутых обрывах Tectonic v2,
 * а корабль Луны — только в достаточно глубоком океане.
 */
public final class SafeJigsawStructure extends Structure {
    public static final MapCodec<SafeJigsawStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.startPool),
            Codec.INT.optionalFieldOf("start_height", 0).forGetter(s -> s.startHeight),
            Codec.INT.optionalFieldOf("max_slope", 4).forGetter(s -> s.maxSlope),
            Codec.INT.optionalFieldOf("check_radius", 5).forGetter(s -> s.checkRadius),
            Codec.BOOL.optionalFieldOf("ocean_only", false).forGetter(s -> s.oceanOnly)
    ).apply(instance, SafeJigsawStructure::new));

    private final Holder<StructureTemplatePool> startPool;
    private final int startHeight;
    private final int maxSlope;
    private final int checkRadius;
    private final boolean oceanOnly;

    public SafeJigsawStructure(
            StructureSettings settings,
            Holder<StructureTemplatePool> startPool,
            int startHeight,
            int maxSlope,
            int checkRadius,
            boolean oceanOnly
    ) {
        super(settings);
        this.startPool = startPool;
        this.startHeight = startHeight;
        this.maxSlope = maxSlope;
        this.checkRadius = checkRadius;
        this.oceanOnly = oceanOnly;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        ChunkPos chunkPos = context.chunkPos();
        int cx = chunkPos.getMiddleBlockX();
        int cz = chunkPos.getMiddleBlockZ();
        int r = Math.max(1, this.checkRadius);

        ChunkGenerator generator = context.chunkGenerator();
        LevelHeightAccessor heightAccessor = context.heightAccessor();
        RandomState randomState = context.randomState();
        int seaLevel = generator.getSeaLevel();

        int[] offsets = {-r, -r / 2, 0, r / 2, r};

        int minSurface = Integer.MAX_VALUE;
        int maxSurface = Integer.MIN_VALUE;

        for (int ox : offsets) {
            for (int oz : offsets) {
                int px = cx + ox;
                int pz = cz + oz;
                int surfaceY = generator.getBaseHeight(px, pz, Heightmap.Types.WORLD_SURFACE_WG, heightAccessor, randomState);
                int floorY = generator.getBaseHeight(px, pz, Heightmap.Types.OCEAN_FLOOR_WG, heightAccessor, randomState);

                if (this.oceanOnly) {
                    if (floorY > seaLevel - 2 || surfaceY > seaLevel + 1) {
                        return Optional.empty();
                    }
                } else {
                    if (floorY < surfaceY || surfaceY <= seaLevel) {
                        return Optional.empty();
                    }
                }

                if (surfaceY < minSurface) {
                    minSurface = surfaceY;
                }
                if (surfaceY > maxSurface) {
                    maxSurface = surfaceY;
                }
            }
        }

        if (!this.oceanOnly && (maxSurface - minSurface) > this.maxSlope) {
            return Optional.empty();
        }

        int surfaceRef = this.oceanOnly ? seaLevel : (this.startHeight < 0 ? maxSurface : minSurface);
        int targetY = surfaceRef + this.startHeight;
        BlockPos startPos = new BlockPos(cx, targetY, cz);

        return JigsawPlacement.addPieces(
                context,
                this.startPool,
                Optional.empty(),
                1,
                startPos,
                false,
                Optional.empty(),
                80,
                PoolAliasLookup.EMPTY,
                DimensionPadding.ZERO,
                LiquidSettings.IGNORE_WATERLOGGING
        );
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.SAFE_JIGSAW.get();
    }
}
