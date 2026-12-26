package de.niclasl.teamwar.worldgen.noise;

import de.niclasl.teamwar.worldgen.surface.ModSurfaceRules;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseSettings;

import java.util.List;

public class ModNoiseGeneratorSettings {

    public static final ResourceKey<NoiseGeneratorSettings> ISLAND_WORLD = ResourceKey.create(
            Registries.NOISE_SETTINGS,
            Identifier.fromNamespaceAndPath("teamwar", "island_world")
    );

    public static void bootstrap(BootstrapContext<NoiseGeneratorSettings> context) {
        var densityFunctions = context.lookup(Registries.DENSITY_FUNCTION);
        var noiseParameters = context.lookup(Registries.NOISE);

        List<Climate.ParameterPoint> spawnTargets = List.of(
                Climate.parameters(
                        Climate.Parameter.span(-1.0F, 1.0F),
                        Climate.Parameter.span(-1.0F, 1.0F),
                        Climate.Parameter.span(-0.11F, 1.0F),
                        Climate.Parameter.span(-1.0F, 1.0F),
                        Climate.Parameter.point(0.0F),
                        Climate.Parameter.span(-1.0F, -0.16F),
                        0.0F
                ),
                Climate.parameters(
                        Climate.Parameter.span(-1.0F, 1.0F),
                        Climate.Parameter.span(-1.0F, 1.0F),
                        Climate.Parameter.span(-0.11F, 1.0F),
                        Climate.Parameter.span(-1.0F, 1.0F),
                        Climate.Parameter.point(0.0F),
                        Climate.Parameter.span(0.16F, 1.0F),
                        0.0F
                )
        );

        NoiseGeneratorSettings settings = new NoiseGeneratorSettings(
                NoiseSettings.create(-64, 384, 1, 2),
                Blocks.STONE.defaultBlockState(),
                Blocks.WATER.defaultBlockState(),
                ModNoiseRouterData.islandNoiseRouter(densityFunctions, noiseParameters),
                ModSurfaceRules.islandSurfaceRules(context.lookup(Registries.BIOME)),
                spawnTargets,
                63,
                false,
                true,
                true,
                false
        );

        context.register(ISLAND_WORLD, settings);
    }
}