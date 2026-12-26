package de.niclasl.teamwar.worldgen.density.function;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.jspecify.annotations.NonNull;

public record CentralVolcanoDensityFunction(
        double centerX,
        double centerZ,
        double baseRadius,
        double craterRadius,
        double peakHeight,
        double craterDepth,
        DensityFunction noise
) implements DensityFunction {

    public static final MapCodec<CentralVolcanoDensityFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.DOUBLE.fieldOf("center_x").orElse(0.0).forGetter(CentralVolcanoDensityFunction::centerX),
                    Codec.DOUBLE.fieldOf("center_z").orElse(0.0).forGetter(CentralVolcanoDensityFunction::centerZ),
                    Codec.DOUBLE.fieldOf("base_radius").forGetter(CentralVolcanoDensityFunction::baseRadius),
                    Codec.DOUBLE.fieldOf("crater_radius").forGetter(CentralVolcanoDensityFunction::craterRadius),
                    Codec.DOUBLE.fieldOf("peak_height").forGetter(CentralVolcanoDensityFunction::peakHeight),
                    Codec.DOUBLE.fieldOf("crater_depth").forGetter(CentralVolcanoDensityFunction::craterDepth),
                    DensityFunction.CODEC.fieldOf("noise").forGetter(CentralVolcanoDensityFunction::noise)
            ).apply(instance, CentralVolcanoDensityFunction::new)
    );

    public static final KeyDispatchDataCodec<CentralVolcanoDensityFunction> KEY_CODEC =
            KeyDispatchDataCodec.of(CODEC);

    @Override
    public double compute(FunctionContext ctx) {
        double dx = ctx.blockX() - centerX;
        double dz = ctx.blockZ() - centerZ;
        double dist = Math.sqrt(dx * dx + dz * dz);

        if (dist >= baseRadius + 32.0) {
            return 0.0;
        }

        double warp = noise.compute(ctx) * 18.0;
        double effectiveDist = Math.max(0.0, dist + warp);

        if (effectiveDist >= baseRadius) {
            return 0.0;
        }

        if (effectiveDist > craterRadius) {
            double t = 1.0 - ((effectiveDist - craterRadius) / (baseRadius - craterRadius));
            double slope = Math.pow(t, 1.35);
            return slope * peakHeight;
        } else {
            double t = effectiveDist / craterRadius;
            double bowl = Mth.smoothstep(t);
            return (peakHeight - craterDepth) + (bowl * craterDepth);
        }
    }

    @Override
    public void fillArray(double @NonNull [] array, ContextProvider provider) {
        provider.fillAllDirectly(array, this);
    }

    @Override
    public @NonNull DensityFunction mapChildren(@NonNull Visitor visitor) {
        return this;
    }

    @Override
    public @NonNull DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new CentralVolcanoDensityFunction(
                centerX,
                centerZ,
                baseRadius,
                craterRadius,
                peakHeight,
                craterDepth,
                noise.mapAll(visitor)
        ));
    }

    @Override
    public double minValue() {
        return 0.0;
    }

    @Override
    public double maxValue() {
        return peakHeight;
    }

    @Override
    public @NonNull KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return KEY_CODEC;
    }
}