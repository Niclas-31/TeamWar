package de.niclasl.teamwar.network;

import de.niclasl.teamwar.TeamWar;
import de.niclasl.voxapi.teamwar.events.ScheduledEventsSavedData;
import de.niclasl.voxapi.core.VoxAPILogger;
import de.niclasl.voxapi.network.payload.NetworkPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

public record CancelEventPayload(UUID eventId) implements NetworkPacket {

    public static final Type<CancelEventPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(TeamWar.MOD_ID, "cancel_event"));

    private static final StreamCodec<ByteBuf, UUID> UUID_CODEC =
            ByteBufCodecs.STRING_UTF8.map(
                    UUID::fromString,
                    UUID::toString
            );

    public static final StreamCodec<ByteBuf, CancelEventPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUID_CODEC,
                    CancelEventPayload::eventId,
                    CancelEventPayload::new
            );

    public static void handle(CancelEventPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {

            if (!(ctx.player().level() instanceof ServerLevel level)) {
                return;
            }

            ScheduledEventsSavedData savedData =
                    level.getServer()
                            .getDataStorage()
                            .computeIfAbsent(ScheduledEventsSavedData.TYPE);

            boolean cancelled = savedData.cancelEvent(msg.eventId());

            if (!cancelled) {
                VoxAPILogger.warn("Could not cancel event: {}", msg.eventId());
                return;
            }

            VoxAPILogger.info("Event cancelled: {}", msg.eventId());
        });
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}