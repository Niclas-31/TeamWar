package de.niclasl.teamwar;

import de.niclasl.teamwar.server.bed.BedManager;
import de.niclasl.teamwar.server.border.BorderManager;
import de.niclasl.teamwar.server.classes.ClassManager;
import de.niclasl.teamwar.server.economy.MoneyManager;
import de.niclasl.teamwar.server.entities.ModEntities;
import de.niclasl.teamwar.server.event.VolcanoEruptionManager;
import de.niclasl.teamwar.server.events.EventScheduler;
import de.niclasl.teamwar.server.events.Events;
import de.niclasl.teamwar.server.game.GameManager;
import de.niclasl.teamwar.server.lobby.LobbyManager;
import de.niclasl.teamwar.server.menu.ModMenuTypes;
import de.niclasl.teamwar.network.ModNetwork;
import de.niclasl.teamwar.server.player.PlayerManager;
import de.niclasl.teamwar.server.pvp.PvPManager;
import de.niclasl.teamwar.server.scoreboard.TeamWarScoreboard;
import de.niclasl.teamwar.server.strength.StrengthManager;
import de.niclasl.teamwar.server.team.TeamManager;
import de.niclasl.teamwar.worldgen.biome_source.ModBiomeSource;
import de.niclasl.teamwar.worldgen.density.IslandDensityFunction;
import de.niclasl.teamwar.worldgen.density.function.ModDensityFunctions;
import de.niclasl.teamwar.worldgen.feature.ModFeatures;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(TeamWar.MOD_ID)
public class TeamWar {
    public static final String MOD_ID = "teamwar";

    private static TeamManager teamManager;
    private static PlayerManager playerManager;
    private static GameManager gameManager;
    private static LobbyManager lobbyManager;
    private static BedManager bedManager;
    private static PvPManager pvpManager;
    private static BorderManager borderManager;
    private static ClassManager classManager;
    private static StrengthManager strengthManager;
    private static TeamWarScoreboard scoreboard;
    private static MoneyManager moneyManager;

    public TeamWar(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.addListener(EventScheduler::onServerTick);
        NeoForge.EVENT_BUS.addListener(VolcanoEruptionManager::onLevelTick);

        ModNetwork.register(modEventBus);

        ModDensityFunctions.register(modEventBus);
        ModFeatures.register(modEventBus);

        IslandDensityFunction.init();
        IslandDensityFunction.REGISTER.register(modEventBus);
        ModBiomeSource.init();
        ModBiomeSource.REGISTER.register(modEventBus);

        ModEntities.register(modEventBus);

        Events.register();

        ModMenuTypes.register(modEventBus);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        MinecraftServer server = event.getServer();

        teamManager = new TeamManager(server);
        playerManager = new PlayerManager(server, 7200);
        gameManager = new GameManager(server);
        lobbyManager = new LobbyManager(server);
        bedManager = new BedManager(server);
        pvpManager = new PvPManager(server);
        borderManager = new BorderManager(server);
        classManager = new ClassManager(server);
        strengthManager = new StrengthManager(server);
        scoreboard = new TeamWarScoreboard(server);
        moneyManager = new MoneyManager(server);
    }

    public static TeamManager getTeamManager() {
        return teamManager;
    }

    public static PlayerManager getPlayerManager() {
        return playerManager;
    }

    public static GameManager getGameManager() {
        return gameManager;
    }

    public static LobbyManager getLobbyManager() {
        return lobbyManager;
    }

    public static BedManager getBedManager() {
        return bedManager;
    }

    public static PvPManager getPvPManager() {
        return pvpManager;
    }

    public static BorderManager getBorderManager() {
        return borderManager;
    }

    public static ClassManager getClassManager() {
        return classManager;
    }

    public static StrengthManager getStrengthManager() {
        return strengthManager;
    }

    public static TeamWarScoreboard getScoreboard() {
        return scoreboard;
    }

    public static MoneyManager getMoneyManager() {
        return moneyManager;
    }
}