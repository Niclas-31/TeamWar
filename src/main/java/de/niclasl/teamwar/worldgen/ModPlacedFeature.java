package de.niclasl.teamwar.worldgen;

import de.niclasl.teamwar.TeamWar;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

import java.util.List;

public class ModPlacedFeature {

    public static final ResourceKey<PlacedFeature> CENTRAL_CRATER_LAVA_PLACED = registerKey("central_crater_lava");
    public static final ResourceKey<PlacedFeature> SMALL_VOLCANO_PLACED = registerKey("small_volcano");

    private static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(TeamWar.MOD_ID, name));
    }

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        context.register(CENTRAL_CRATER_LAVA_PLACED,
                new PlacedFeature(configuredFeatures.getOrThrow(ModConfiguredFeatures.CENTRAL_CRATER_LAVA_CONFIGURED), List.of()));

        context.register(SMALL_VOLCANO_PLACED,
                new PlacedFeature(
                        configuredFeatures.getOrThrow(ModConfiguredFeatures.SMALL_VOLCANO_CONFIGURED),
                        List.of(
                                RarityFilter.onAverageOnceEvery(10),
                                InSquarePlacement.spread(),
                                PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                                BiomeFilter.biome()
                        )
                ));
    }
}