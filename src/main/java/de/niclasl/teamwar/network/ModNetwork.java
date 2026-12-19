package de.niclasl.teamwar.network;

import de.niclasl.voxapi.network.VoxAPINetwork;
import net.neoforged.bus.api.IEventBus;

public class ModNetwork {

  public static void register(IEventBus modEventBus) {
      VoxAPINetwork.registerPayloads(
              modEventBus,
              "1",
              network -> network.registerToServer(
                      CreateEventPayload.TYPE,
                      CreateEventPayload.STREAM_CODEC,
                      CreateEventPayload::handle
              )
      );

      VoxAPINetwork.registerPayloads(
              modEventBus,
              "1",
              network -> network.registerToServer(
                      CancelEventPayload.TYPE,
                      CancelEventPayload.STREAM_CODEC,
                      CancelEventPayload::handle
              )
      );

      VoxAPINetwork.registerPayloads(
              modEventBus,
              "1",
              network -> network.registerToClient(
                      SyncCalendarPayload.TYPE,
                      SyncCalendarPayload.STREAM_CODEC,
                      SyncCalendarPayload::handle
              )
      );
  }
}