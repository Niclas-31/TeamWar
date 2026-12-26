package de.niclasl.teamwar.worldgen.density.function;

import com.mojang.serialization.MapCodec;
import de.niclasl.teamwar.worldgen.density.IslandDensity;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.jetbrains.annotations.NotNull;

public class IslandContinentalNoiseFunction implements DensityFunction {
    public static final IslandContinentalNoiseFunction INSTANCE = new IslandContinentalNoiseFunction();

    public static final MapCodec<IslandContinentalNoiseFunction> CODEC =
            MapCodec.unit(IslandContinentalNoiseFunction::new);

    private static final double ISLAND_DISTANCE = 500.0;

    private static final double LARGE_ISLAND_RADIUS = 240.0;
    private static final double SMALL_ISLAND_RADIUS = 110.0;

    @Override
    public double compute(FunctionContext context) {
        return calculate(context.blockX(), context.blockZ());
    }

    private static double calculate(double x, double z) {

        double volcano = IslandDensity.calculate(
                x, z, 0, 0, LARGE_ISLAND_RADIUS
        );

        double ice = IslandDensity.calculate(
                x, z, -ISLAND_DISTANCE, -ISLAND_DISTANCE, SMALL_ISLAND_RADIUS
        );

        double desert = IslandDensity.calculate(
                x, z, ISLAND_DISTANCE, -ISLAND_DISTANCE, SMALL_ISLAND_RADIUS
        );

        double tropical = IslandDensity.calculate(
                x, z, -ISLAND_DISTANCE, ISLAND_DISTANCE, SMALL_ISLAND_RADIUS
        );

        double plains = IslandDensity.calculate(
                x, z, ISLAND_DISTANCE, ISLAND_DISTANCE, SMALL_ISLAND_RADIUS
        );

        return Math.max(volcano, Math.max(Math.max(ice, desert), Math.max(tropical, plains)));
    }

    @Override
    public void fillArray(double @NotNull [] output, @NotNull ContextProvider contextProvider) {
        for (int i = 0; i < output.length; i++) {
            FunctionContext context = contextProvider.forIndex(i);
            output[i] = compute(context);
        }
    }

    @Override
    public @NotNull DensityFunction mapChildren(@NotNull Visitor visitor) {
        return this;
    }

    @Override
    public double minValue() {
        return -1.0;
    }

    @Override
    public double maxValue() {
        return 1.0;
    }

    @Override
    public @NotNull KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return KeyDispatchDataCodec.of(CODEC);
    }
}