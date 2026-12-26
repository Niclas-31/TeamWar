package de.niclasl.teamwar.worldgen;

import de.niclasl.teamwar.TeamWar;
import de.niclasl.teamwar.worldgen.feature.ModFeatures;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class ModConfiguredFeatures {

    public static final ResourceKey<ConfiguredFeature<?, ?>> CENTRAL_CRATER_LAVA_CONFIGURED = registerKey("central_crater_lava");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_VOLCANO_CONFIGURED = registerKey("small_volcano");

    public static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, Identifier.fromNamespaceAndPath(TeamWar.MOD_ID, name));
    }

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(CENTRAL_CRATER_LAVA_CONFIGURED,
                new ConfiguredFeature<>(ModFeatures.CENTRAL_CRATER_LAVA.get(), NoneFeatureConfiguration.INSTANCE));

        context.register(SMALL_VOLCANO_CONFIGURED,
                new ConfiguredFeature<>(ModFeatures.SMALL_VOLCANO.get(), NoneFeatureConfiguration.INSTANCE));
    }
}
