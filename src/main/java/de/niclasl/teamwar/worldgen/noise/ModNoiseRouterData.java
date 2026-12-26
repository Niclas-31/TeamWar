package de.niclasl.teamwar.worldgen.noise;

import de.niclasl.teamwar.TeamWar;
import de.niclasl.teamwar.worldgen.density.function.CentralVolcanoDensityFunction;
import de.niclasl.teamwar.worldgen.density.function.IslandContinentalNoiseFunction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.TerrainProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.CubicSpline;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class ModNoiseRouterData {

    private static final ResourceKey<DensityFunction> CONTINENTS = createKey("overworld/continents");
    private static final ResourceKey<DensityFunction> DEPTH = createKey("overworld/depth");
    private static final ResourceKey<DensityFunction> EROSION = createKeyWithDefaultNamespace("overworld/erosion");
    private static final ResourceKey<DensityFunction> RIDGES = createKeyWithDefaultNamespace("overworld/ridges");
    private static final ResourceKey<DensityFunction> RIDGES_FOLDED = createKeyWithDefaultNamespace("overworld/ridges_folded");
    private static final ResourceKey<DensityFunction> OFFSET = createKey("overworld/offset");
    private static final ResourceKey<DensityFunction> FACTOR = createKey("overworld/factor");
    private static final ResourceKey<DensityFunction> SLOPED_CHEESE = createKey("overworld/sloped_cheese");
    private static final ResourceKey<DensityFunction> JAGGEDNESS = createKey("overworld/jaggedness");
    private static final ResourceKey<DensityFunction> BASE_3D_NOISE = createKeyWithDefaultNamespace("overworld/base_3d_noise");

    private static final ResourceKey<DensityFunction> CAVE_ENTRANCES = createKeyWithDefaultNamespace("overworld/caves/entrances");
    private static final ResourceKey<DensityFunction> SPAGHETTI_2D = createKeyWithDefaultNamespace("overworld/caves/spaghetti_2d");
    private static final ResourceKey<DensityFunction> SPAGHETTI_ROUGHNESS = createKeyWithDefaultNamespace("overworld/caves/spaghetti_roughness_function");
    private static final ResourceKey<DensityFunction> PILLARS = createKeyWithDefaultNamespace("overworld/caves/pillars");
    private static final ResourceKey<DensityFunction> NOODLE = createKeyWithDefaultNamespace("overworld/caves/noodle");

    public static final ResourceKey<DensityFunction> CENTRAL_VOLCANO = createKey("overworld/central_volcano");

    private static ResourceKey<DensityFunction> createKey(String name) {
        return ResourceKey.create(Registries.DENSITY_FUNCTION, Identifier.fromNamespaceAndPath(TeamWar.MOD_ID, name));
    }

    private static ResourceKey<DensityFunction> createKeyWithDefaultNamespace(String name) {
        return ResourceKey.create(Registries.DENSITY_FUNCTION, Identifier.withDefaultNamespace(name));
    }

    public static void bootstrap(BootstrapContext<DensityFunction> context) {
        HolderGetter<NormalNoise.NoiseParameters> noises = context.lookup(Registries.NOISE);
        HolderGetter<DensityFunction> functions = context.lookup(Registries.DENSITY_FUNCTION);

        DensityFunction centralVolcano = new CentralVolcanoDensityFunction(
                0.0,
                0.0,
                180.0,
                32.0,
                1.35,
                0.65,
                DensityFunctions.noise(noises.getOrThrow(Noises.SURFACE), 0.25, 0.0)
        );

        var volcanoHolder = context.register(CENTRAL_VOLCANO, centralVolcano);

        DensityFunctions.Spline.Coordinate continents = new DensityFunctions.Spline.Coordinate(getFunction(functions, CONTINENTS));
        DensityFunctions.Spline.Coordinate erosion = new DensityFunctions.Spline.Coordinate(getFunction(functions, EROSION));
        DensityFunctions.Spline.Coordinate ridgesFolded = new DensityFunctions.Spline.Coordinate(getFunction(functions, RIDGES_FOLDED));

        CubicSpline<DensityFunctions.Spline.Coordinate> offsetSpline =
                TerrainProvider.overworldOffset(continents, erosion, ridgesFolded, false);

        DensityFunction vanillaOffset = DensityFunctions.flatCache(
                DensityFunctions.cache2d(
                        DensityFunctions.add(
                                DensityFunctions.mul(
                                        DensityFunctions.blendOffset(),
                                        DensityFunctions.add(
                                                DensityFunctions.constant(1.0),
                                                DensityFunctions.mul(
                                                        DensityFunctions.constant(-1.0),
                                                        DensityFunctions.cacheOnce(DensityFunctions.blendAlpha())
                                                )
                                        )
                                ),
                                DensityFunctions.mul(
                                        DensityFunctions.add(
                                                DensityFunctions.constant(-0.5037500262260437),
                                                DensityFunctions.spline(offsetSpline)
                                        ),
                                        DensityFunctions.cacheOnce(DensityFunctions.blendAlpha())
                                )
                        )
                )
        );

        context.register(OFFSET, DensityFunctions.flatCache(
                DensityFunctions.cache2d(
                        DensityFunctions.add(
                                vanillaOffset,
                                new DensityFunctions.HolderHolder(volcanoHolder)
                        )
                )
        ));

        context.register(
                CONTINENTS,
                DensityFunctions.flatCache(IslandContinentalNoiseFunction.INSTANCE)
        );

        context.register(
                DEPTH,
                DensityFunctions.add(
                        DensityFunctions.yClampedGradient(-64, 320, 1.5, -1.5),
                        getFunction(functions, OFFSET)
                )
        );

        DensityFunctions.Spline.Coordinate continentsCoord =
                new DensityFunctions.Spline.Coordinate(getFunction(functions, CONTINENTS));
        DensityFunctions.Spline.Coordinate erosionCoord =
                new DensityFunctions.Spline.Coordinate(getFunction(functions, EROSION));
        DensityFunctions.Spline.Coordinate ridgesCoord =
                new DensityFunctions.Spline.Coordinate(getFunction(functions, RIDGES));
        DensityFunctions.Spline.Coordinate ridgesFoldedCoord =
                new DensityFunctions.Spline.Coordinate(getFunction(functions, RIDGES_FOLDED));

        CubicSpline<DensityFunctions.Spline.Coordinate> factorSpline =
                TerrainProvider.overworldFactor(continentsCoord, erosionCoord, ridgesCoord, ridgesFoldedCoord, false);

        context.register(
                FACTOR,
                DensityFunctions.flatCache(
                        DensityFunctions.cache2d(
                                DensityFunctions.add(
                                        DensityFunctions.constant(10.0),
                                        DensityFunctions.mul(
                                                DensityFunctions.blendAlpha(),
                                                DensityFunctions.add(
                                                        DensityFunctions.constant(-10.0),
                                                        DensityFunctions.spline(factorSpline)
                                                )
                                        )
                                )
                        )
                )
        );

        DensityFunction jaggedNoise = DensityFunctions.noise(noises.getOrThrow(Noises.JAGGED), 1500.0, 0.0);

        DensityFunction jaggedTerm = DensityFunctions.flatCache(
                DensityFunctions.mul(
                        getFunction(functions, JAGGEDNESS),
                        jaggedNoise.halfNegative()
                )
        );

        DensityFunction slopedCheese = DensityFunctions.add(
                DensityFunctions.mul(
                        DensityFunctions.constant(4.0),
                        DensityFunctions.mul(
                                DensityFunctions.add(
                                        getFunction(functions, DEPTH),
                                        jaggedTerm
                                ),
                                getFunction(functions, FACTOR)
                        ).quarterNegative()
                ),
                getFunction(functions, BASE_3D_NOISE)
        );

        context.register(SLOPED_CHEESE, slopedCheese);

        var jaggednessSpline = TerrainProvider.overworldJaggedness(
                continentsCoord,
                erosionCoord,
                ridgesCoord,
                ridgesFoldedCoord,
                false
        );

        context.register(
                JAGGEDNESS,
                DensityFunctions.flatCache(
                        DensityFunctions.cache2d(
                                DensityFunctions.add(
                                        DensityFunctions.constant(0.0),
                                        DensityFunctions.mul(
                                                DensityFunctions.blendAlpha(),
                                                DensityFunctions.add(
                                                        DensityFunctions.constant(-0.0),
                                                        DensityFunctions.spline(jaggednessSpline)
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static DensityFunction getFunction(HolderGetter<DensityFunction> getter, ResourceKey<DensityFunction> key) {
        return new DensityFunctions.HolderHolder(getter.getOrThrow(key));
    }

    public static NoiseRouter islandNoiseRouter(
            HolderGetter<DensityFunction> densityFunctions,
            HolderGetter<NormalNoise.NoiseParameters> noiseParameters
    ) {
        DensityFunction barrier = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.AQUIFER_BARRIER), 1.0, 0.5);
        DensityFunction fluidFloodedness = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.AQUIFER_FLUID_LEVEL_FLOODEDNESS), 1.0, 0.67);
        DensityFunction fluidSpread = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.AQUIFER_FLUID_LEVEL_SPREAD), 1.0, 0.7142857142857143);
        DensityFunction lava = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.AQUIFER_LAVA));

        DensityFunction shiftX = getFunction(densityFunctions, ResourceKey.create(Registries.DENSITY_FUNCTION, Identifier.withDefaultNamespace("shift_x")));
        DensityFunction y = getFunction(densityFunctions, ResourceKey.create(Registries.DENSITY_FUNCTION, Identifier.withDefaultNamespace("y")));
        DensityFunction shiftZ = getFunction(densityFunctions, ResourceKey.create(Registries.DENSITY_FUNCTION, Identifier.withDefaultNamespace("shift_z")));

        DensityFunction temperature = DensityFunctions.shiftedNoise2d(shiftX, shiftZ, 0.25, noiseParameters.getOrThrow(Noises.TEMPERATURE));
        DensityFunction vegetation = DensityFunctions.shiftedNoise2d(shiftX, shiftZ, 0.25, noiseParameters.getOrThrow(Noises.VEGETATION));

        DensityFunction continents = getFunction(densityFunctions, CONTINENTS);
        DensityFunction erosion = getFunction(densityFunctions, EROSION);
        DensityFunction depth = getFunction(densityFunctions, DEPTH);
        DensityFunction ridges = getFunction(densityFunctions, RIDGES);
        DensityFunction offset = getFunction(densityFunctions, OFFSET);
        DensityFunction factor = getFunction(densityFunctions, FACTOR);
        DensityFunction slopedCheese = getFunction(densityFunctions, SLOPED_CHEESE);

        DensityFunction preliminarySurfaceDensity = DensityFunctions.add(
                DensityFunctions.constant(-0.390625),
                yGradientWrapper(
                        DensityFunctions.add(
                                DensityFunctions.constant(-0.703125),
                                DensityFunctions.mul(
                                        DensityFunctions.constant(4.0),
                                        DensityFunctions.mul(
                                                DensityFunctions.add(
                                                        DensityFunctions.yClampedGradient(-64, 320, 1.5, -1.5),
                                                        DensityFunctions.cache2d(offset)
                                                ),
                                                DensityFunctions.cache2d(factor)
                                        ).quarterNegative()
                                )
                        ).clamp(-64.0, 64.0)
                )
        );

        DensityFunction upperBound = DensityFunctions.add(
                DensityFunctions.constant(128.0),
                DensityFunctions.mul(
                        DensityFunctions.constant(-128.0),
                        DensityFunctions.add(
                                DensityFunctions.mul(
                                        DensityFunctions.constant(0.2734375),
                                        DensityFunctions.cache2d(factor).invert()
                                ),
                                DensityFunctions.mul(
                                        DensityFunctions.constant(-1.0),
                                        DensityFunctions.cache2d(offset)
                                )
                        )
                )
        ).clamp(-40.0, 320.0);

        DensityFunction preliminarySurfaceLevel = DensityFunctions.findTopSurface(
                preliminarySurfaceDensity,
                upperBound,
                -64,
                8
        );

        DensityFunction entrances = getFunction(densityFunctions, CAVE_ENTRANCES);
        DensityFunction pillars = getFunction(densityFunctions, PILLARS);

        DensityFunction undergroundCaves = DensityFunctions.max(
                DensityFunctions.min(
                        DensityFunctions.min(
                                DensityFunctions.add(
                                        DensityFunctions.mul(
                                                DensityFunctions.constant(4.0),
                                                DensityFunctions.noise(noiseParameters.getOrThrow(Noises.CAVE_LAYER), 1.0, 8.0).square()
                                        ),
                                        DensityFunctions.add(
                                                DensityFunctions.add(
                                                        DensityFunctions.constant(0.27),
                                                        DensityFunctions.noise(noiseParameters.getOrThrow(Noises.CAVE_CHEESE), 1.0, 0.6666666666666666)
                                                ).clamp(-1.0, 1.0),
                                                DensityFunctions.add(
                                                        DensityFunctions.constant(1.5),
                                                        DensityFunctions.mul(DensityFunctions.constant(-0.64), DensityFunctions.cacheOnce(slopedCheese))
                                                ).clamp(0.0, 0.5)
                                        )
                                ),
                                entrances
                        ),
                        DensityFunctions.add(
                                getFunction(densityFunctions, SPAGHETTI_2D),
                                getFunction(densityFunctions, SPAGHETTI_ROUGHNESS)
                        )
                ),
                DensityFunctions.rangeChoice(
                        pillars,
                        -1000000.0,
                        0.03,
                        DensityFunctions.constant(-1000000.0),
                        pillars
                )
        );

        DensityFunction terrainAndCaves = DensityFunctions.rangeChoice(
                DensityFunctions.cacheOnce(slopedCheese),
                -1000000.0,
                1.5625,
                DensityFunctions.min(
                        DensityFunctions.cacheOnce(slopedCheese),
                        DensityFunctions.mul(DensityFunctions.constant(5.0), entrances)
                ),
                undergroundCaves
        );

        DensityFunction finalDensity = DensityFunctions.min(
                DensityFunctions.mul(
                        DensityFunctions.constant(0.64),
                        DensityFunctions.interpolated(
                                DensityFunctions.blendDensity(yGradientWrapper(terrainAndCaves))
                        )
                ).squeeze(),
                getFunction(densityFunctions, NOODLE)
        );

        DensityFunction veinToggle = yLimitedInterpolatable(
                y,
                DensityFunctions.noise(noiseParameters.getOrThrow(Noises.ORE_VEININESS), 1.5, 1.5)
        );
        DensityFunction veinA = yLimitedInterpolatable(
                y,
                DensityFunctions.noise(noiseParameters.getOrThrow(Noises.ORE_VEIN_A), 4.0, 4.0)
        ).abs();
        DensityFunction veinB = yLimitedInterpolatable(
                y,
                DensityFunctions.noise(noiseParameters.getOrThrow(Noises.ORE_VEIN_B), 4.0, 4.0)
        ).abs();
        DensityFunction veinRidged = DensityFunctions.add(
                DensityFunctions.constant(-0.07999999821186066),
                DensityFunctions.max(veinA, veinB)
        );
        DensityFunction veinGap = DensityFunctions.noise(noiseParameters.getOrThrow(Noises.ORE_GAP));
        return new NoiseRouter(
                barrier,
                fluidFloodedness,
                fluidSpread,
                lava,
                temperature,
                vegetation,
                continents,
                erosion,
                depth,
                ridges,
                preliminarySurfaceLevel,
                finalDensity,
                veinToggle,
                veinRidged,
                veinGap
        );
    }

    private static DensityFunction yGradientWrapper(DensityFunction input) {
        DensityFunction topGradient = DensityFunctions.add(
                DensityFunctions.constant(-0.078125),
                DensityFunctions.mul(
                        DensityFunctions.yClampedGradient(240, 256, 1.0, 0.0),
                        DensityFunctions.add(DensityFunctions.constant(0.078125), input)
                )
        );
        return DensityFunctions.add(
                DensityFunctions.constant(0.1171875),
                DensityFunctions.mul(
                        DensityFunctions.yClampedGradient(-64, -40, 0.0, 1.0),
                        DensityFunctions.add(DensityFunctions.constant(-0.1171875), topGradient)
                )
        );
    }

    private static DensityFunction yLimitedInterpolatable(DensityFunction y, DensityFunction whenInRange) {
        return DensityFunctions.interpolated(DensityFunctions.rangeChoice(y, -60, 51, whenInRange, DensityFunctions.constant(0)));
    }
}