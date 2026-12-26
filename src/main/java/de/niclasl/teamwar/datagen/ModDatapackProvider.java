package de.niclasl.teamwar.datagen;

import de.niclasl.teamwar.TeamWar;
import de.niclasl.teamwar.worldgen.ModConfiguredFeatures;
import de.niclasl.teamwar.worldgen.ModPlacedFeature;
import de.niclasl.teamwar.worldgen.ModWorldPresets;
import de.niclasl.teamwar.worldgen.biome.data.ModBiomeData;
import de.niclasl.teamwar.worldgen.noise.ModNoiseGeneratorSettings;
import de.niclasl.teamwar.worldgen.noise.ModNoiseRouterData;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class ModDatapackProvider extends DatapackBuiltinEntriesProvider {
    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, ModConfiguredFeatures::bootstrap)
            .add(Registries.PLACED_FEATURE, ModPlacedFeature::bootstrap)
            .add(Registries.BIOME, ModBiomeData::bootstrap)
            .add(Registries.DENSITY_FUNCTION, ModNoiseRouterData::bootstrap)
            .add(Registries.NOISE_SETTINGS, ModNoiseGeneratorSettings::bootstrap)
            .add(Registries.WORLD_PRESET, ModWorldPresets::bootstrap);

    public ModDatapackProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(TeamWar.MOD_ID));
    }
}