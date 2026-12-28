package de.niclasl.teamwar.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class SmallVolcanoFeature extends Feature<NoneFeatureConfiguration> {

    private final int centralVolcanoX;
    private final int centralVolcanoZ;
    private final int minDistanceFromCenter;

    public SmallVolcanoFeature(
            Codec<NoneFeatureConfiguration> codec,
            int centralVolcanoX,
            int centralVolcanoZ,
            int minDistanceFromCenter
    ) {
        super(codec);
        this.centralVolcanoX = centralVolcanoX;
        this.centralVolcanoZ = centralVolcanoZ;
        this.minDistanceFromCenter = minDistanceFromCenter;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int cx = origin.getX();
        int cz = origin.getZ();

        double distToMain = Math.hypot(cx - centralVolcanoX, cz - centralVolcanoZ);
        if (distToMain < minDistanceFromCenter) {
            return false;
        }

        int centerSurfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, cx, cz);
        if (centerSurfaceY <= level.getSeaLevel() + 2) {
            return false;
        }

        BlockPos groundPos = new BlockPos(cx, centerSurfaceY - 1, cz);
        BlockState groundState = level.getBlockState(groundPos);
        if (!groundState.isFaceSturdy(level, groundPos, Direction.UP) || !groundState.getFluidState().isEmpty()) {
            return false;
        }

        int baseRadius = random.nextIntBetweenInclusive(8, 13);
        int craterRadius = Math.max(2, baseRadius / 3);
        int peakHeight = random.nextIntBetweenInclusive(10, 18);
        int craterDepth = Math.max(4, peakHeight / 2);

        double phaseA = random.nextDouble() * Math.PI * 2.0;
        double phaseB = random.nextDouble() * Math.PI * 2.0;

        int peakY = centerSurfaceY + peakHeight;
        int lavaY = peakY - craterDepth + 2;

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int dx = -baseRadius - 2; dx <= baseRadius + 2; dx++) {
            for (int dz = -baseRadius - 2; dz <= baseRadius + 2; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist < 0.001) {
                    dist = 0.001;
                }

                double angle = Math.atan2(dz, dx);
                double warp = Math.sin(angle * 3.0 + phaseA) * 1.1 + Math.cos(angle * 5.0 + phaseB) * 0.6;
                double effectiveDist = Math.max(0.0, dist + warp);

                if (effectiveDist > baseRadius) {
                    continue;
                }

                int x = cx + dx;
                int z = cz + dz;
                int localFloorY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);

                if (localFloorY <= level.getSeaLevel()) {
                    continue;
                }

                int targetY;
                boolean insideCrater = effectiveDist <= craterRadius;
                if (!insideCrater) {
                    double t = 1.0 - ((effectiveDist - craterRadius) / (baseRadius - craterRadius));
                    double slope = Math.pow(t, 1.25);
                    targetY = (int) Math.round(Mth.lerp(slope, localFloorY, peakY));
                } else {
                    double t = effectiveDist / craterRadius;
                    double bowl = Mth.smoothstep(t);
                    targetY = (int) Math.round((peakY - craterDepth) + (bowl * craterDepth));
                }

                for (int y = localFloorY - 3; y <= targetY; y++) {
                    pos.set(x, y, z);
                    BlockState block = pickVolcanoBlock(y, targetY, peakY, insideCrater, random);
                    level.setBlock(pos, block, Block.UPDATE_CLIENTS);
                }

                if (insideCrater && targetY < lavaY) {
                    for (int y = targetY + 1; y <= lavaY; y++) {
                        pos.set(x, y, z);
                        level.setBlock(pos, Blocks.LAVA.defaultBlockState(), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }

        Marker marker = new Marker(EntityTypes.MARKER, level.getLevel());

        marker.setPos(cx + 0.5, centerSurfaceY, cz + 0.5);

        level.addFreshEntity(marker);

        return true;
    }

    private BlockState pickVolcanoBlock(int y, int surfaceY, int peakY, boolean insideCrater, RandomSource random) {
        if (insideCrater && y >= surfaceY - 1) {
            return random.nextFloat() < 0.45f
                    ? Blocks.MAGMA_BLOCK.defaultBlockState()
                    : Blocks.BLACKSTONE.defaultBlockState();
        }

        if (y >= peakY - 3) {
            float roll = random.nextFloat();
            if (roll < 0.12f) {
                return Blocks.MAGMA_BLOCK.defaultBlockState();
            }
            if (roll < 0.80f) {
                return Blocks.BLACKSTONE.defaultBlockState();
            }
            return Blocks.BASALT.defaultBlockState();
        }

        float roll = random.nextFloat();
        if (roll < 0.60f) {
            return Blocks.BLACKSTONE.defaultBlockState();
        }
        if (roll < 0.88f) {
            return Blocks.BASALT.defaultBlockState();
        }
        return Blocks.STONE.defaultBlockState();
    }
}