package de.niclasl.teamwar.server.event;

import de.niclasl.teamwar.TeamWar;
import de.niclasl.teamwar.server.bed.BedSavedData;
import de.niclasl.teamwar.server.classes.PlayerUpgradeSavedData;
import de.niclasl.teamwar.server.economy.MoneySavedData;
import de.niclasl.teamwar.server.game.GameManager;
import de.niclasl.teamwar.server.game.GameSavedData;
import de.niclasl.teamwar.server.game.GameState;
import de.niclasl.teamwar.server.lobby.LobbyManager;
import de.niclasl.teamwar.server.lobby.LobbySavedData;
import de.niclasl.teamwar.network.SyncCalendarPayload;
import de.niclasl.teamwar.server.player.PlayerManager;
import de.niclasl.teamwar.server.player.PlayerSavedData;
import de.niclasl.teamwar.server.scoreboard.TeamWarScoreboard;
import de.niclasl.teamwar.server.team.TeamManager;
import de.niclasl.teamwar.server.team.TeamSavedData;
import de.niclasl.voxapi.teamwar.events.ScheduledEventsSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = TeamWar.MOD_ID, value = Dist.DEDICATED_SERVER)
public class ServerEvents {

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        MinecraftServer server = player.level().getServer();

        ScheduledEventsSavedData events = server.getDataStorage().computeIfAbsent(ScheduledEventsSavedData.TYPE);

        PacketDistributor.sendToPlayer(player, new SyncCalendarPayload(events.getCalendarEventData()));

        PlayerManager playerManager = TeamWar.getPlayerManager();
        LobbyManager lobbyManager = TeamWar.getLobbyManager();
        TeamWarScoreboard scoreboard = TeamWar.getScoreboard();
        TeamManager teamManager = TeamWar.getTeamManager();

        if (teamManager.containsViewers(player.getUUID())) {
            player.setGameMode(GameType.SPECTATOR);
        } else {
            player.setGameMode(GameType.SURVIVAL);
        }

        playerManager.playerJoin(player);

        if (GameManager.getGameState() == GameState.LOBBY) {
            BlockPos lobby = lobbyManager.getLobbySpawn();

            if (lobby == null) {
                return;
            }

            lobbyManager.teleportToLobby(player);
            lobbyManager.addPlayerToLobby(player);
            scoreboard.createScoreboard();
        }
    }

    @SubscribeEvent
    public static void onPlayerQuit(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        PlayerManager playerManager = TeamWar.getPlayerManager();
        LobbyManager lobbyManager = TeamWar.getLobbyManager();

        playerManager.playerQuit(player);

        if (GameManager.getGameState() == GameState.LOBBY) {
            lobbyManager.removePlayerFromLobby(player);
        }
    }

    @SubscribeEvent
    public static void onWorldTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        MinecraftServer server = level.getServer();

        BedSavedData bed = server.getDataStorage().computeIfAbsent(BedSavedData.TYPE);

        if (bed.isDirty()) {
            server.getDataStorage().saveAndJoin();
            bed.setDirty(false);
        }

        PlayerUpgradeSavedData upgrade = server.getDataStorage().computeIfAbsent(PlayerUpgradeSavedData.TYPE);

        if (upgrade.isDirty()) {
            server.getDataStorage().saveAndJoin();
            upgrade.setDirty(false);
        }

        MoneySavedData money = server.getDataStorage().computeIfAbsent(MoneySavedData.TYPE);

        if (money.isDirty()) {
            server.getDataStorage().saveAndJoin();
            money.setDirty(false);
        }

        GameSavedData game = server.getDataStorage().computeIfAbsent(GameSavedData.TYPE);

        if (game.isDirty()) {
            server.getDataStorage().saveAndJoin();
            game.setDirty(false);
        }

        LobbySavedData lobby = server.getDataStorage().computeIfAbsent(LobbySavedData.TYPE);

        if (lobby.isDirty()) {
            server.getDataStorage().saveAndJoin();
            lobby.setDirty(false);
        }

        PlayerSavedData player = server.getDataStorage().computeIfAbsent(PlayerSavedData.TYPE);

        if (player.isDirty()) {
            server.getDataStorage().saveAndJoin();
            player.setDirty(false);
        }

        TeamSavedData team = server.getDataStorage().computeIfAbsent(TeamSavedData.TYPE);

        if (team.isDirty()) {
            server.getDataStorage().saveAndJoin();
            team.setDirty(false);
        }

        ScheduledEventsSavedData events = server.getDataStorage().computeIfAbsent(ScheduledEventsSavedData.TYPE);

        if (events.isDirty()) {
            server.getDataStorage().saveAndJoin();
            PacketDistributor.sendToAllPlayers(new SyncCalendarPayload(events.getCalendarEventData()));
            events.setDirty(false);
        }
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getTo() == Level.END) {
            ServerPlayer player = (ServerPlayer) event.getEntity();

            LobbyManager lobbyManager = TeamWar.getLobbyManager();

            lobbyManager.teleportToLobby(player);

            var advancements = player.getAdvancements();
            var advancement = player.level().getServer()
                    .getAdvancements()
                    .get(Identifier.withDefaultNamespace("end/root"));

            if (advancement != null) {
                var progress = advancements.getOrStartProgress(advancement);

                for (String criterion : progress.getCompletedCriteria()) {
                    advancements.revoke(advancement, criterion);
                }
            }
        }
    }
}