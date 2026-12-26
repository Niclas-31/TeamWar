package de.niclasl.teamwar.datagen;

import de.niclasl.teamwar.TeamWar;
import de.niclasl.teamwar.datagen.loottables.ModChestLootTableProvider;
import de.niclasl.teamwar.datagen.loottables.ModEntityLootTableProvider;
import de.niclasl.teamwar.datagen.tags.ModWorldPresetTagProvider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Collections;
import java.util.List;

@EventBusSubscriber(modid = TeamWar.MOD_ID)
public class Datagen {

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        var lookup = event.getLookupProvider();

        event.createDatapackRegistryObjects(ModDatapackProvider.BUILDER);

        event.createProvider(ModWorldPresetTagProvider::new);

        generator.addProvider(true, new LootTableProvider(
                output,
                Collections.emptySet(),
                List.of(
                        new LootTableProvider.SubProviderEntry(ModEntityLootTableProvider::new, LootContextParamSets.ENTITY),
                        new LootTableProvider.SubProviderEntry(ModChestLootTableProvider::new, LootContextParamSets.CHEST)
                ),
                lookup
        ));
    }
}