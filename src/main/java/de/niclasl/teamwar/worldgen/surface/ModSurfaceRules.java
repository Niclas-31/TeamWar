package de.niclasl.teamwar.worldgen.surface;

import de.niclasl.teamwar.worldgen.biome.ModBiomes;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.worldgen.SurfaceRuleData;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;

public class ModSurfaceRules {

    private static SurfaceRules.RuleSource makeStateRule(Block block) {
        return SurfaceRules.state(block.defaultBlockState());
    }

    public static SurfaceRules.RuleSource islandSurfaceRules(HolderGetter<Biome> biomes) {
        SurfaceRules.RuleSource vulkanBlocks = SurfaceRules.sequence(
                SurfaceRules.ifTrue(
                        SurfaceRules.noiseCondition2d(Noises.SURFACE, -0.4, 0.6),
                        makeStateRule(Blocks.BASALT)
                ),
                SurfaceRules.ifTrue(
                        SurfaceRules.noiseCondition2d(Noises.SURFACE, -1.0, -0.4),
                        makeStateRule(Blocks.BLACKSTONE)
                ),
                makeStateRule(Blocks.STONE)
        );

        SurfaceRules.RuleSource vulkanRule = SurfaceRules.ifTrue(
                SurfaceRules.isBiome(biomes, ModBiomes.VOLCANO),
                SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, vulkanBlocks),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, vulkanBlocks)
                )
        );

        return SurfaceRules.sequence(
                vulkanRule,
                SurfaceRuleData.overworld(biomes)
        );
    }
}