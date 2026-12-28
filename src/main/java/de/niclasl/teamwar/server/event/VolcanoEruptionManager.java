package de.niclasl.teamwar.server.event;

import de.niclasl.teamwar.worldgen.biome.ModBiomes;
import de.niclasl.voxapi.core.VoxAPILogger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.List;

public class VolcanoEruptionManager {

    private static final List<ActiveEruption> ACTIVE_ERUPTIONS = new ArrayList<>();
    private static int cooldownTicks = 20 * 60 * 3;

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || level.dimension() != Level.OVERWORLD) {
            return;
        }

        RandomSource random = level.getRandom();

        if (level.getGameTime() % 10 == 0) {
            tickDormantWhiteSmoke(level, random);
        }

        if (cooldownTicks > 0) {
            cooldownTicks--;
        } else if (ACTIVE_ERUPTIONS.isEmpty()) {
            BlockPos craterPos = findEruptionTarget(level, random);

            if (craterPos != null) {
                boolean isMain = craterPos.getX() * craterPos.getX()
                        + craterPos.getZ() * craterPos.getZ() < 40 * 40;

                startEruption(level, craterPos, isMain);

                cooldownTicks = random.nextIntBetweenInclusive(
                        20 * 60 * 5,
                        20 * 60 * 12
                );
            } else {
                cooldownTicks = 20 * 15;
            }
        }

        ACTIVE_ERUPTIONS.removeIf(eruption ->
                level.hasChunk(eruption.craterCenter.getX() >> 4, eruption.craterCenter.getZ() >> 4)
                        && !tickEruption(level, eruption, random)
        );
    }

    private static void tickDormantWhiteSmoke(ServerLevel level, RandomSource random) {
        BlockPos mainCenter = new BlockPos(0, 200, 0);

        if (level.getChunkSource().hasChunk(0, 0)
                && hasNotActiveEruptionNear(0, 0, 50)
                && level.getBiome(mainCenter).is(ModBiomes.VOLCANO)) {

            int y = level.getHeight(
                    Heightmap.Types.WORLD_SURFACE,
                    0,
                    0
            );

            spawnRisingSmokeColumn(
                    level,
                    new BlockPos(0, y, 0),
                    ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    6, 8.0, 0.08, 0.16, random
            );
        }

        for (BlockPos markerPos : getLoadedVolcanoPositions(level)) {
            int x = markerPos.getX();
            int z = markerPos.getZ();

            if (!hasNotActiveEruptionNear(x, z, 20)) {
                continue;
            }

            int y = level.getHeight(
                    Heightmap.Types.WORLD_SURFACE,
                    x,
                    z
            ) - 1;

            BlockPos surfacePos = new BlockPos(x, y, z);

            if (y > level.getSeaLevel() + 8
                    && level.getBiome(surfacePos).is(ModBiomes.VOLCANO)
                    && level.getBlockState(surfacePos).is(Blocks.LAVA)
                    && random.nextFloat() < 0.15f) {

                spawnRisingSmokeColumn(
                        level,
                        surfacePos.above(),
                        ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        2, 1.2, 0.06, 0.12, random
                );
            }
        }
    }

    private static List<BlockPos> getLoadedVolcanoPositions(ServerLevel level) {
        List<BlockPos> positions = new ArrayList<>();

        for (Marker marker : level.getEntities(
                EntityTypes.MARKER,
                EntitySelector.NO_SPECTATORS
        )) {
            positions.add(marker.blockPosition());
        }

        return positions;
    }

    private static boolean hasNotActiveEruptionNear(int x, int z, int radius) {
        for (ActiveEruption e : ACTIVE_ERUPTIONS) {
            double dx = e.craterCenter.getX() - x;
            double dz = e.craterCenter.getZ() - z;
            if (dx * dx + dz * dz <= radius * radius) {
                return false;
            }
        }
        return true;
    }

    public static void startEruption(ServerLevel level, BlockPos craterPos, boolean isMainVolcano) {
        int maxScanRadius = isMainVolcano ? 52 : 8;
        int baseLavaY = craterPos.getY();

        int lowestRimY = Integer.MAX_VALUE;
        List<BlockPos> lowestRimSpots = new ArrayList<>();

        for (int angleDeg = 0; angleDeg < 360; angleDeg += 15) {
            double rad = Math.toRadians(angleDeg);
            double cos = Math.cos(rad);
            double sin = Math.sin(rad);

            int peakAlongRay = Integer.MIN_VALUE;
            BlockPos peakPos = null;

            for (int r = 4; r <= maxScanRadius; r++) {
                int x = craterPos.getX() + (int) Math.round(cos * r);
                int z = craterPos.getZ() + (int) Math.round(sin * r);
                int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
                if (surfaceY > peakAlongRay) {
                    peakAlongRay = surfaceY;
                    peakPos = new BlockPos(x, surfaceY, z);
                }
            }

            if (peakPos != null && peakAlongRay > baseLavaY + 2) {
                if (peakAlongRay < lowestRimY) {
                    lowestRimY = peakAlongRay;
                    lowestRimSpots.clear();
                    lowestRimSpots.add(peakPos);
                } else if (peakAlongRay <= lowestRimY + 2) {
                    lowestRimSpots.add(peakPos);
                }
            }
        }

        if (lowestRimY == Integer.MAX_VALUE) {
            lowestRimY = baseLavaY + (isMainVolcano ? 12 : 4);
        }

        ACTIVE_ERUPTIONS.add(new ActiveEruption(
                craterPos,
                isMainVolcano,
                baseLavaY,
                lowestRimY,
                maxScanRadius,
                lowestRimSpots
        ));
    }

    private static boolean tickEruption(ServerLevel level, ActiveEruption e, RandomSource random) {
        BlockPos center = e.craterCenter;
        double spread = e.isMainVolcano ? 14.0 : 2.5;

        switch (e.phase) {
            case BLACK_SMOKE -> {
                e.phaseTicks--;
                if (e.phaseTicks % 25 == 0) {
                    level.playSound(null, center, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.AMBIENT, 4.0f, 0.4f);
                }

                spawnRisingSmokeColumn(level, center.atY(e.currentLavaY + 1), ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, e.isMainVolcano ? 28 : 8, spread, 0.18, 0.42, random);
                spawnRisingSmokeColumn(level, center.atY(e.currentLavaY + 2), ParticleTypes.LARGE_SMOKE, e.isMainVolcano ? 35 : 10, spread, 0.22, 0.50, random);
                spawnRisingSmokeColumn(level, center.atY(e.currentLavaY + 2), ParticleTypes.SQUID_INK, e.isMainVolcano ? 25 : 6, spread * 0.8, 0.15, 0.35, random);

                if (e.phaseTicks <= 0) {
                    e.phase = Phase.RISING_LAVA;
                    e.phaseTicks = 12;
                }
                return true;
            }

            case RISING_LAVA -> {
                spawnRisingSmokeColumn(level, center.atY(e.currentLavaY + 1), ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, e.isMainVolcano ? 22 : 6, spread, 0.18, 0.40, random);
                spawnRisingSmokeColumn(level, center.atY(e.currentLavaY + 1), ParticleTypes.LARGE_SMOKE, e.isMainVolcano ? 25 : 8, spread, 0.20, 0.45, random);

                e.phaseTicks--;
                if (e.phaseTicks <= 0) {
                    if (e.currentLavaY < e.overflowLavaY) {
                        e.currentLavaY++;
                        fillCraterUpToLevel(level, center, e.maxScanRadius, e.currentLavaY);
                        level.playSound(null, center, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 3.0f, 0.55f);
                        e.phaseTicks = 12;
                    } else {
                        for (BlockPos rimSpot : e.overflowSpots) {
                            BlockPos spout = rimSpot.above();
                            level.setBlock(spout, Blocks.LAVA.defaultBlockState(), Block.UPDATE_ALL);
                            e.placedOverflowSources.add(spout);
                        }
                        e.phase = Phase.ERUPTING;
                        e.phaseTicks = e.isMainVolcano ? 260 : 140;
                    }
                }
                return true;
            }

            case ERUPTING -> {
                e.phaseTicks--;

                if (e.phaseTicks % 15 == 0) {
                    level.playSound(null, center, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 4.0f, 0.55f + random.nextFloat() * 0.2f);
                }

                if (e.phaseTicks % 4 == 0) {
                    int count = e.isMainVolcano ? 3 : 1;
                    for (int i = 0; i < count; i++) {spawnVolcanicBomb(level, center, e.currentLavaY + 2, e.isMainVolcano, random);
                    }
                }
                spawnRisingSmokeColumn(level, center.atY(e.currentLavaY + 1), ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, e.isMainVolcano ? 25 : 8, spread, 0.25, 0.55, random);
                spawnRisingSmokeColumn(level, center.atY(e.currentLavaY + 1), ParticleTypes.FLAME, e.isMainVolcano ? 25 : 8, spread * 0.7, 0.25, 0.60, random);
                if (e.phaseTicks <= 0) {
                    e.phase = Phase.COOLING;
                    e.phaseTicks = 20;
                }
                return true;
            }
            case COOLING -> {
                e.phaseTicks--;
                if (e.phaseTicks <= 0) {
                    if (!e.placedOverflowSources.isEmpty()) {
                        for (BlockPos pos : e.placedOverflowSources) {
                            if (level.getBlockState(pos).is(Blocks.LAVA)) {
                                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                            }
                        }
                        e.placedOverflowSources.clear();
                    }
                    if (e.currentLavaY > e.baseLavaY) {
                        clearCraterAtLevel(level, center, e.maxScanRadius, e.currentLavaY);
                        e.currentLavaY--;
                        e.phaseTicks = 15;
                        return true;
                    }
                    return false;
                }
                return true;
            }
        }
        return false;
    }

    private static void spawnRisingSmokeColumn(
            ServerLevel level,
            BlockPos origin,
            ParticleOptions particle,
            int count,
            double spreadXZ,
            double minUpSpeed,
            double maxUpSpeed,
            RandomSource random
    ) {
        for (int i = 0; i < count; i++) {
            double px = origin.getX() + 0.5 + (random.nextDouble() * 2.0 - 1.0) * spreadXZ;
            double py = origin.getY() + random.nextDouble() * 1.5;
            double pz = origin.getZ() + 0.5 + (random.nextDouble() * 2.0 - 1.0) * spreadXZ;
            double vx = (random.nextDouble() - 0.5) * 0.08;
            double vy = minUpSpeed + random.nextDouble() * (maxUpSpeed - minUpSpeed);
            double vz = (random.nextDouble() - 0.5) * 0.08;
            for (ServerPlayer player : level.players()) {
                if (player.blockPosition().distSqr(origin) <= 512 * 512) {
                    level.sendParticles(player, particle, true, false, px, py, pz, 0, vx, vy, vz, 1.0);
                }
            }
        }
    }

    private static void fillCraterUpToLevel(ServerLevel level, BlockPos center, int maxRadius, int y) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -maxRadius; dx <= maxRadius; dx++) {
            for (int dz = -maxRadius; dz <= maxRadius; dz++) {
                if (dx * dx + dz * dz > maxRadius * maxRadius) {
                    continue;
                }
                int x = center.getX() + dx;
                int z = center.getZ() + dz;
                pos.set(x, y, z);

                BlockState below = level.getBlockState(pos.below());
                if (level.getBlockState(pos).isAir() && (below.is(Blocks.LAVA) || below.isSolidRender())) {
                    level.setBlock(pos, Blocks.LAVA.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
    }

    private static void clearCraterAtLevel(ServerLevel level, BlockPos center, int maxRadius, int y) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -maxRadius; dx <= maxRadius; dx++) {
            for (int dz = -maxRadius; dz <= maxRadius; dz++) {
                pos.set(center.getX() + dx, y, center.getZ() + dz);
                if (level.getBlockState(pos).is(Blocks.LAVA)) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
    }

    private static BlockPos findEruptionTarget(ServerLevel level, RandomSource random) {
        List<BlockPos> candidates = new ArrayList<>();

        BlockPos mainCenter = new BlockPos(0, 200, 0);

        if (level.getChunkSource().hasChunk(0, 0)
                && level.getBiome(mainCenter).is(ModBiomes.VOLCANO)) {

            int centerY = level.getHeight(
                    Heightmap.Types.WORLD_SURFACE,
                    0,
                    0
            );

            BlockPos mainCrater = new BlockPos(0, centerY - 1, 0);

            if (level.getBlockState(mainCrater).is(Blocks.LAVA)) {
                candidates.add(mainCrater);
            }
        }

        List<BlockPos> markerPositions = getLoadedVolcanoPositions(level);

        VoxAPILogger.info(
                "Loaded volcano markers: {}",
                markerPositions.size()
        );

        for (BlockPos markerPos : markerPositions) {
            int x = markerPos.getX();
            int z = markerPos.getZ();

            int surfaceY = level.getHeight(
                    Heightmap.Types.WORLD_SURFACE,
                    x,
                    z
            );

            BlockPos craterPos = new BlockPos(x, surfaceY - 1, z);

            VoxAPILogger.info(
                    "Volcano marker: {}, surfaceY: {}, block: {}, biome: {}",
                    markerPos,
                    surfaceY,
                    level.getBlockState(craterPos),
                    level.getBiome(craterPos).unwrapKey()
            );

            if (surfaceY > level.getSeaLevel() + 8
                    && level.getBiome(craterPos).is(ModBiomes.VOLCANO)
                    && level.getBlockState(craterPos).is(Blocks.LAVA)) {

                candidates.add(craterPos);
            }
        }

        if (candidates.isEmpty()) {
            return null;
        }

        return candidates.get(random.nextInt(candidates.size()));
    }

    private static void spawnVolcanicBomb(ServerLevel level, BlockPos center, int spawnY, boolean isMainVolcano, RandomSource random) {
        int offsetRange = isMainVolcano ? 16 : 2;
        double spawnX = center.getX() + 0.5 + random.nextIntBetweenInclusive(-offsetRange, offsetRange);
        double spawnZ = center.getZ() + 0.5 + random.nextIntBetweenInclusive(-offsetRange, offsetRange);
        BlockState bombState = random.nextFloat() < 0.65f
                ? Blocks.MAGMA_BLOCK.defaultBlockState()
                : Blocks.BLACKSTONE.defaultBlockState();
        FallingBlockEntity bomb = FallingBlockEntity.fall(level, BlockPos.containing(spawnX, spawnY, spawnZ), bombState);
        bomb.setRemainingFireTicks(200);
        bomb.time = 1;
        double angle = random.nextDouble() * Math.PI * 2.0;
        double horizontalSpeed = isMainVolcano ? 0.45 + random.nextDouble() * 0.85 : 0.20 + random.nextDouble() * 0.35;
        double verticalSpeed = isMainVolcano ? 1.15 + random.nextDouble() * 0.65 : 0.65 + random.nextDouble() * 0.35;
        bomb.setDeltaMovement(new Vec3(
                Math.cos(angle) * horizontalSpeed,
                verticalSpeed,
                Math.sin(angle) * horizontalSpeed
        ));
    }
    private enum Phase {
        BLACK_SMOKE,
        RISING_LAVA,
        ERUPTING,
        COOLING
    }
    private static class ActiveEruption {
        final BlockPos craterCenter;
        final boolean isMainVolcano;
        final int baseLavaY;
        final int overflowLavaY;
        final int maxScanRadius;
        final List<BlockPos> overflowSpots;
        final List<BlockPos> placedOverflowSources = new ArrayList<>();
        Phase phase = Phase.BLACK_SMOKE;
        int phaseTicks = 140;
        int currentLavaY;
        ActiveEruption(BlockPos craterCenter, boolean isMainVolcano, int baseLavaY, int overflowLavaY, int maxScanRadius, List<BlockPos> overflowSpots) {
            this.craterCenter = craterCenter;
            this.isMainVolcano = isMainVolcano;
            this.baseLavaY = baseLavaY;
            this.overflowLavaY = overflowLavaY;
            this.maxScanRadius = maxScanRadius;
            this.overflowSpots = overflowSpots;
            this.currentLavaY = baseLavaY;
        }
    }
}