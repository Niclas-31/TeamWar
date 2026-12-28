package de.niclasl.teamwar.server.classes;

import de.niclasl.teamwar.TeamWar;
import net.minecraft.server.MinecraftServer;

import java.util.Objects;
import java.util.UUID;

public class ClassManager {

    private final PlayerUpgradeSavedData data;

    public ClassManager(MinecraftServer server) {
        this.data = server.getDataStorage()
                .computeIfAbsent(PlayerUpgradeSavedData.TYPE);
    }

    public PlayerUpgrades getUpgrades(UUID uuid, PlayerClass playerClass) {

        Objects.requireNonNull(uuid);
        Objects.requireNonNull(playerClass);

        PlayerUpgrades playerUpgrades = data.playerUpgrades.get(uuid);

        if (playerUpgrades == null ||
                playerUpgrades.getPlayerClass() != playerClass) {

            return createPlayer(uuid, playerClass);
        }

        return playerUpgrades;
    }

    public PlayerUpgrades createPlayer(UUID uuid, PlayerClass playerClass) {

        PlayerUpgrades playerUpgrades =
                new PlayerUpgrades(uuid, playerClass);

        data.playerUpgrades.put(uuid, playerUpgrades);
        data.setDirty();

        return playerUpgrades;
    }

    public boolean upgradePlayer(UUID uuid, ClassUpgrade upgrade) {
        PlayerUpgrades playerUpgrades = data.playerUpgrades.get(uuid);

        if (playerUpgrades == null) {
            return false;
        }

        if (!playerUpgrades.hasUpgrade(upgrade)) {
            return false;
        }

        if (!playerUpgrades.upgrade(upgrade)) {
            return false;
        }

        data.setDirty();

        return true;
    }

    public PlayerClass getClass(UUID uuid) {
        return TeamWar.getTeamManager().getPlayerClass(uuid);
    }
}