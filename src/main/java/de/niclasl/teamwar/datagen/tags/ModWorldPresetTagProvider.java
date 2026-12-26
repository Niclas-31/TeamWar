package de.niclasl.teamwar.datagen.tags;

import de.niclasl.teamwar.TeamWar;
import de.niclasl.teamwar.worldgen.ModWorldPresets;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.WorldPresetTags;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

import java.util.concurrent.CompletableFuture;

public class ModWorldPresetTagProvider extends TagsProvider<WorldPreset> {

    public ModWorldPresetTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.WORLD_PRESET, lookupProvider, TeamWar.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        this.tag(WorldPresetTags.NORMAL)
                .add(ModWorldPresets.ISLAND_WORLD);
    }
}