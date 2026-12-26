package de.niclasl.teamwar.worldgen.feature;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModFeatures {

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, "teamwar");

    public static final DeferredHolder<Feature<?>, CentralCraterLavaFeature> CENTRAL_CRATER_LAVA =
            FEATURES.register("central_crater_lava", () -> new CentralCraterLavaFeature(
                    NoneFeatureConfiguration.CODEC,
                    0,
                    0,
                    32,
                    8
            ));

    public static final DeferredHolder<Feature<?>, SmallVolcanoFeature> SMALL_VOLCANO =
            FEATURES.register("small_volcano", () -> new SmallVolcanoFeature(
                    NoneFeatureConfiguration.CODEC,
                    0,
                    0,
                    110
            ));

    public static void register(IEventBus eventBus) {
        FEATURES.register(eventBus);
    }
}