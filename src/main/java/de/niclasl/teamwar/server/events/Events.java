package de.niclasl.teamwar.server.events;

import de.niclasl.teamwar.TeamWar;
import de.niclasl.voxapi.registry.VoxRegistry;
import de.niclasl.voxapi.teamwar.events.EventType;
import de.niclasl.voxapi.teamwar.events.ShadowKnight;
import net.minecraft.resources.Identifier;

public class Events {
    public static final VoxRegistry<EventType> EVENTS = new VoxRegistry<>();

    public static void register() {
        EVENTS.register(
                Identifier.fromNamespaceAndPath(TeamWar.MOD_ID, "shadow_knight"),
                new EventType(ShadowKnight::new));
    }

    public static EventType getEventType(Identifier id) {
        return EVENTS.get(id);
    }
}