package de.niclasl.teamwar.worldgen.biome_source;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.niclasl.teamwar.worldgen.biome.ModBiomes;
import de.niclasl.teamwar.worldgen.density.IslandDensity;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import org.jspecify.annotations.NonNull;

import java.util.stream.Stream;

public class IslandBiomeSource extends BiomeSource {

    public static final MapCodec<IslandBiomeSource> CODEC =
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Biome.CODEC.fieldOf("ocean")
                            .forGetter(source -> source.ocean),
                    Biome.CODEC.fieldOf("volcano")
                            .forGetter(source -> source.volcano),
                    Biome.CODEC.fieldOf("snowy_taiga")
                            .forGetter(source -> source.snowyTaiga),
                    Biome.CODEC.fieldOf("desert")
                            .forGetter(source -> source.desert),
                    Biome.CODEC.fieldOf("jungle")
                            .forGetter(source -> source.jungle),
                    Biome.CODEC.fieldOf("plains")
                            .forGetter(source -> source.plains)
            ).apply(instance, IslandBiomeSource::new));

    private static final double ISLAND_DISTANCE = 500.0;

    private static final double LARGE_ISLAND_RADIUS = 250.0;
    private static final double SMALL_ISLAND_RADIUS = 120.0;

    private final Holder<Biome> ocean;
    private final Holder<Biome> volcano;
    private final Holder<Biome> snowyTaiga;
    private final Holder<Biome> desert;
    private final Holder<Biome> jungle;
    private final Holder<Biome> plains;

    public IslandBiomeSource(Holder<Biome> ocean, Holder<Biome> volcano, Holder<Biome> snowyTaiga,
                             Holder<Biome> desert, Holder<Biome> jungle, Holder<Biome> plains) {
        this.ocean = ocean;
        this.volcano = volcano;
        this.snowyTaiga = snowyTaiga;
        this.desert = desert;
        this.jungle = jungle;
        this.plains = plains;
    }

    public IslandBiomeSource(HolderGetter<Biome> biomes) {
        this.ocean = biomes.getOrThrow(Biomes.DEEP_OCEAN);
        this.volcano = biomes.getOrThrow(ModBiomes.VOLCANO);
        this.snowyTaiga = biomes.getOrThrow(Biomes.SNOWY_TAIGA);
        this.desert = biomes.getOrThrow(Biomes.DESERT);
        this.jungle = biomes.getOrThrow(Biomes.JUNGLE);
        this.plains = biomes.getOrThrow(Biomes.PLAINS);
    }

    @Override
    protected @NonNull MapCodec<? extends BiomeSource> codec() {
        return CODEC;
    }

    @Override
    protected @NonNull Stream<Holder<Biome>> collectPossibleBiomes() {
        return Stream.of(
                ocean,
                volcano,
                snowyTaiga,
                desert,
                jungle,
                plains
        );
    }

    @Override
    public @NonNull Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.@NonNull Sampler sampler) {
        int blockX = (x << 2) + 2;
        int blockZ = (z << 2) + 2;

        if (IslandDensity.isInside(
                blockX, blockZ, 0, 0, LARGE_ISLAND_RADIUS,
                -0.15
        )) {
            return volcano;
        }

        if (IslandDensity.isInside(
                blockX, blockZ, -ISLAND_DISTANCE, -ISLAND_DISTANCE, SMALL_ISLAND_RADIUS,
                -0.15
        )) {
            return snowyTaiga;
        }

        if (IslandDensity.isInside(
                blockX, blockZ, ISLAND_DISTANCE, -ISLAND_DISTANCE, SMALL_ISLAND_RADIUS,
                -0.15
        )) {
            return desert;
        }

        if (IslandDensity.isInside(
                blockX, blockZ, -ISLAND_DISTANCE, ISLAND_DISTANCE, SMALL_ISLAND_RADIUS,
                -0.15
        )) {
            return jungle;
        }

        if (IslandDensity.isInside(
                blockX, blockZ, ISLAND_DISTANCE, ISLAND_DISTANCE, SMALL_ISLAND_RADIUS,
                -0.15
        )) {
            return plains;
        }

        return ocean;
    }
}