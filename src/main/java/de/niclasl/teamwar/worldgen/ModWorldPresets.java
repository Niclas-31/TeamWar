package de.niclasl.teamwar.worldgen;

import de.niclasl.teamwar.worldgen.biome_source.IslandBiomeSource;
import de.niclasl.teamwar.worldgen.noise.ModNoiseGeneratorSettings;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

import java.util.Map;

public class ModWorldPresets {

    public static final ResourceKey<WorldPreset> ISLAND_WORLD = ResourceKey.create(
            Registries.WORLD_PRESET,
            Identifier.fromNamespaceAndPath("teamwar", "island_world")
    );

    public static void bootstrap(BootstrapContext<WorldPreset> context) {
        HolderGetter<DimensionType> dimensionTypes = context.lookup(Registries.DIMENSION_TYPE);
        HolderGetter<NoiseGeneratorSettings> noiseSettings = context.lookup(Registries.NOISE_SETTINGS);
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderGetter<MultiNoiseBiomeSourceParameterList> multiNoiseLists =
                context.lookup(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST);

        Holder<DimensionType> overworldDim = dimensionTypes.getOrThrow(BuiltinDimensionTypes.OVERWORLD);
        Holder<NoiseGeneratorSettings> islandNoise = noiseSettings.getOrThrow(ModNoiseGeneratorSettings.ISLAND_WORLD);

        BiomeSource overworldBiomeSource = new IslandBiomeSource(biomes);

        LevelStem overworldStem = new LevelStem(
                overworldDim,
                new NoiseBasedChunkGenerator(overworldBiomeSource, islandNoise)
        );

        LevelStem netherStem = new LevelStem(
                dimensionTypes.getOrThrow(BuiltinDimensionTypes.NETHER),
                new NoiseBasedChunkGenerator(
                        MultiNoiseBiomeSource.createFromPreset(multiNoiseLists.getOrThrow(MultiNoiseBiomeSourceParameterLists.NETHER)),
                        noiseSettings.getOrThrow(NoiseGeneratorSettings.NETHER)
                )
        );

        LevelStem endStem = new LevelStem(
                dimensionTypes.getOrThrow(BuiltinDimensionTypes.END),
                new NoiseBasedChunkGenerator(
                        TheEndBiomeSource.create(biomes),
                        noiseSettings.getOrThrow(NoiseGeneratorSettings.END)
                )
        );

        context.register(
                ISLAND_WORLD,
                new WorldPreset(Map.of(
                        LevelStem.OVERWORLD, overworldStem,
                        LevelStem.NETHER, netherStem,
                        LevelStem.END, endStem
                ))
        );
    }
}