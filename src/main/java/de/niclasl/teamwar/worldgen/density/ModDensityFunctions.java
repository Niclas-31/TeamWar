package de.niclasl.teamwar.worldgen.density;

import com.mojang.serialization.MapCodec;
import de.niclasl.teamwar.TeamWar;
import de.niclasl.teamwar.worldgen.density.function.CentralVolcanoDensityFunction;
import de.niclasl.teamwar.worldgen.density.function.IslandContinentalNoiseFunction;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDensityFunctions {
    public static final DeferredRegister<MapCodec<? extends DensityFunction>> DENSITY_FUNCTION_TYPES =
            DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, TeamWar.MOD_ID);

    public static void init() {
        DENSITY_FUNCTION_TYPES.register("islandcont", () -> IslandContinentalNoiseFunction.CODEC);
        DENSITY_FUNCTION_TYPES.register("central_volcano", () -> CentralVolcanoDensityFunction.CODEC);
    }

    public static void register(IEventBus eventBus) {
        init();
        DENSITY_FUNCTION_TYPES.register(eventBus);
    }
}