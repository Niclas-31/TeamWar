package de.niclasl.teamwar.worldgen.biome;

import de.niclasl.teamwar.TeamWar;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

public class ModBiomes {
    public static final ResourceKey<Biome> VOLCANO =
            ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(TeamWar.MOD_ID, "volcano"));
}