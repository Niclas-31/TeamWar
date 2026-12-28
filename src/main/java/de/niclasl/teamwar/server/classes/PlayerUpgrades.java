package de.niclasl.teamwar.server.classes;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class PlayerUpgrades {

    private final UUID playerId;
    private final PlayerClass playerClass;

    private final Map<ClassUpgrade, Integer> upgrades = new HashMap<>();

    public PlayerUpgrades(UUID playerId, PlayerClass playerClass) {
        this.playerId = Objects.requireNonNull(playerId);
        this.playerClass = Objects.requireNonNull(playerClass);

        for (ClassUpgrade upgrade : playerClass.getAvailableUpgrades()) {
            upgrades.put(upgrade, 0);
        }
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public PlayerClass getPlayerClass() {
        return playerClass;
    }

    public Map<ClassUpgrade, Integer> getUpgrades() {
        return Collections.unmodifiableMap(upgrades);
    }

    public int getLevel(ClassUpgrade upgrade) {
        return upgrades.getOrDefault(upgrade, 0);
    }

    public boolean hasUpgrade(ClassUpgrade upgrade) {
        return upgrades.containsKey(upgrade);
    }

    public void setLevel(ClassUpgrade upgrade, int level) {
        if (!hasUpgrade(upgrade)) {
            return;
        }

        if (level < 0 || level > upgrade.getMaxLevel()) {
            return;
        }

        upgrades.put(upgrade, level);
    }

    public boolean upgrade(ClassUpgrade upgrade) {
        if (!hasUpgrade(upgrade)) {
            return false;
        }

        int currentLevel = getLevel(upgrade);

        if (!upgrade.canUpgrade(currentLevel)) {
            return false;
        }

        upgrades.put(upgrade, currentLevel + 1);

        return true;
    }

    public int getBonus(ClassUpgrade upgrade) {
        return upgrade.getBonus(getLevel(upgrade));
    }

    public boolean isMaxLevel(ClassUpgrade upgrade) {
        return upgrade.isMaxLevel(getLevel(upgrade));
    }
}