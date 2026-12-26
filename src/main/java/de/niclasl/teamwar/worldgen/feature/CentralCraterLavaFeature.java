package de.niclasl.teamwar.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class CentralCraterLavaFeature extends Feature<NoneFeatureConfiguration> {

    private final int centerX;
    private final int centerZ;
    private final int craterRadius;
    private final int rimOffsetBelowLowestEdge;

    public CentralCraterLavaFeature(
            Codec<NoneFeatureConfiguration> codec,
            int centerX,
            int centerZ,
            int craterRadius,
            int rimOffsetBelowLowestEdge
    ) {
        super(codec);
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.craterRadius = craterRadius;
        this.rimOffsetBelowLowestEdge = rimOffsetBelowLowestEdge;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        BlockPos origin = context.origin();
        int chunkMinX = Math.floorDiv(origin.getX(), 16) * 16;
        int chunkMinZ = Math.floorDiv(origin.getZ(), 16) * 16;
        int chunkMaxX = chunkMinX + 15;
        int chunkMaxZ = chunkMinZ + 15;

        int scanRadius = craterRadius + 6;

        if (chunkMaxX < centerX - scanRadius || chunkMinX > centerX + scanRadius
                || chunkMaxZ < centerZ - scanRadius || chunkMinZ > centerZ + scanRadius) {
            return false;
        }

        WorldGenLevel level = context.level();
        ChunkGenerator generator = context.chunkGenerator();
        RandomState randomState = level.getLevel().getChunkSource().randomState();
        RandomSource random = context.random();

        int minRimY = Integer.MAX_VALUE;
        for (int angleDeg = 0; angleDeg < 360; angleDeg += 10) {
            double rad = Math.toRadians(angleDeg);
            int rimX = centerX + (int) Math.round(Math.cos(rad) * craterRadius);
            int rimZ = centerZ + (int) Math.round(Math.sin(rad) * craterRadius);
            int surfaceY = generator.getBaseHeight(rimX, rimZ, Heightmap.Types.WORLD_SURFACE_WG, level, randomState);
            if (surfaceY < minRimY) {
                minRimY = surfaceY;
            }
        }

        int centerFloorY = generator.getBaseHeight(centerX, centerZ, Heightmap.Types.WORLD_SURFACE_WG, level, randomState);
        int lavaLevelY = Math.max(centerFloorY + 4, minRimY - rimOffsetBelowLowestEdge);
        if (lavaLevelY >= minRimY - 1) {
            lavaLevelY = minRimY - 2;
        }

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean placedAny = false;

        for (int x = chunkMinX; x <= chunkMaxX; x++) {
            for (int z = chunkMinZ; z <= chunkMaxZ; z++) {
                double dx = x - centerX;
                double dz = z - centerZ;
                if (dx * dx + dz * dz > scanRadius * scanRadius) {
                    continue;
                }

                int floorY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);

                if (floorY <= lavaLevelY) {
                    pos.set(x, floorY - 1, z);
                    BlockState crust = (lavaLevelY - floorY <= 2 && random.nextFloat() < 0.65f)
                            ? Blocks.MAGMA_BLOCK.defaultBlockState()
                            : Blocks.BLACKSTONE.defaultBlockState();
                    level.setBlock(pos, crust, Block.UPDATE_CLIENTS);

                    for (int y = floorY; y <= lavaLevelY; y++) {
                        pos.set(x, y, z);
                        if (level.getBlockState(pos).isAir()) {
                            level.setBlock(pos, Blocks.LAVA.defaultBlockState(), Block.UPDATE_CLIENTS);
                        }
                    }
                    placedAny = true;
                } else if (floorY <= lavaLevelY + 2) {
                    pos.set(x, floorY - 1, z);
                    if (random.nextFloat() < 0.35f) {
                        level.setBlock(pos, Blocks.MAGMA_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
                        placedAny = true;
                    }
                }
            }
        }

        return placedAny;
    }
}